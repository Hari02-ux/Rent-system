package com.rental.platform.service;

import com.rental.platform.dto.DashboardDtos;
import com.rental.platform.model.Booking;
import com.rental.platform.model.BookingStatus;
import com.rental.platform.model.User;
import com.rental.platform.repository.BookingRepository;
import com.rental.platform.repository.ReviewRepository;
import com.rental.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TrustScoreService {

    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public DashboardDtos.UserTrustSummary recalculate(User user) {
        var bookings = bookingRepository.findByRenter(user);
        int completedReturns = (int) bookings.stream().filter(b -> b.getStatus() == BookingStatus.COMPLETED).count();
        int lateReturns = (int) bookings.stream()
            .filter(b -> b.getStatus() == BookingStatus.COMPLETED && !b.isReturnedOnTime())
            .count();
        int cancellations = (int) bookings.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();
        int disputes = (int) bookings.stream().filter(Booking::isDisputeRaised).count();

        double avgRating = reviewRepository.averageRatingForUser(user.getId());
        int ratingComponent = (int) Math.round(avgRating * 12);
        int timelyReturnComponent = Math.min(35, completedReturns * 5);
        int punctualityPenalty = lateReturns * 8;
        int cancellationPenalty = cancellations * 6;
        int disputePenalty = disputes * 12;

        int score = Math.max(0, Math.min(100, 40 + ratingComponent + timelyReturnComponent
            - punctualityPenalty - cancellationPenalty - disputePenalty));

        user.setTrustScore(score);
        user.setTrustLevel(score >= 80 ? "HIGH" : score >= 55 ? "MEDIUM" : "LOW");
        userRepository.save(user);

        auditLogService.log("User", user.getId().toString(), "TRUST_SCORE_UPDATED",
            "Score recalculated to " + score + " with rating=" + avgRating);

        return new DashboardDtos.UserTrustSummary(
            score,
            user.getTrustLevel(),
            avgRating,
            completedReturns,
            lateReturns,
            cancellations,
            disputes
        );
    }
}
