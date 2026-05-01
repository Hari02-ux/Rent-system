package com.rental.platform.service;

import com.rental.platform.dto.ReviewDtos;
import com.rental.platform.exception.ApiException;
import com.rental.platform.model.Review;
import com.rental.platform.model.User;
import com.rental.platform.repository.ReviewRepository;
import com.rental.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final AssetService assetService;
    private final TrustScoreService trustScoreService;
    private final AuditLogService auditLogService;

    public ReviewDtos.ReviewResponse create(ReviewDtos.ReviewRequest request, User reviewer) {
        var booking = bookingService.findEntity(request.bookingId());
        if (!booking.getRenter().getId().equals(reviewer.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the renter can create a review for this booking");
        }
        User reviewedUser = userRepository.findById(request.reviewedUserId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reviewed user not found"));

        Review review = Review.builder()
            .booking(booking)
            .reviewer(reviewer)
            .reviewedUser(reviewedUser)
            .asset(request.assetId() != null ? assetService.findEntity(request.assetId()) : null)
            .rating(request.rating())
            .comment(request.comment())
            .build();

        Review saved = reviewRepository.save(review);
        trustScoreService.recalculate(reviewedUser);
        auditLogService.log("Review", saved.getId().toString(), "CREATED", "Review submitted with rating " + saved.getRating());
        return toResponse(saved);
    }

    public List<ReviewDtos.ReviewResponse> byAsset(UUID assetId) {
        return reviewRepository.findByAssetId(assetId).stream().map(this::toResponse).toList();
    }

    private ReviewDtos.ReviewResponse toResponse(Review review) {
        return new ReviewDtos.ReviewResponse(
            review.getId(),
            review.getRating(),
            review.getComment(),
            review.getReviewer().getFullName(),
            review.getReviewedUser().getFullName()
        );
    }
}
