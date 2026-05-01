package com.rental.platform.service;

import com.rental.platform.dto.BookingDtos;
import com.rental.platform.exception.ApiException;
import com.rental.platform.model.Asset;
import com.rental.platform.model.Booking;
import com.rental.platform.model.BookingStatus;
import com.rental.platform.model.User;
import com.rental.platform.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final AssetService assetService;
    private final PaymentService paymentService;
    private final AuditLogService auditLogService;
    private final TrustScoreService trustScoreService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional(readOnly = true)
    public List<BookingDtos.BookingResponse> listForUser(User user) {
        return bookingRepository.findByRenter(user).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDtos.BookingResponse> listForOwner(User owner) {
        return bookingRepository.findByAssetOwner(owner).stream().map(this::toResponse).toList();
    }

    public Booking findEntity(UUID bookingId) {
        return bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    @Transactional
    public BookingDtos.BookingResponse createBooking(BookingDtos.BookingRequest request, User renter) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End date must be after start date");
        }

        Asset asset = assetService.findEntity(request.assetId());
        if (!asset.isAvailable()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Asset is unavailable");
        }

        List<BookingStatus> activeStatuses = List.of(
            BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.ACTIVE, BookingStatus.COMPLETED
        );
        if (!bookingRepository.findConflicts(asset.getId(), request.startDate(), request.endDate(), activeStatuses).isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "Requested dates overlap with an existing booking");
        }

        long days = Math.max(1, ChronoUnit.DAYS.between(request.startDate(), request.endDate()) + 1);
        BigDecimal amount = asset.getDailyRate().multiply(BigDecimal.valueOf(days));

        Booking booking = Booking.builder()
            .asset(asset)
            .renter(renter)
            .startDate(request.startDate())
            .endDate(request.endDate())
            .status(BookingStatus.CONFIRMED)
            .bookingAmount(amount)
            .depositAmount(asset.getSecurityDeposit())
            .build();

        Booking saved = bookingRepository.save(booking);
        paymentService.createAuthorizedPayment(saved);
        auditLogService.log("Booking", saved.getId().toString(), "CREATED", "Booking confirmed and payment authorized");
        publishCalendar(saved);
        return toResponse(saved);
    }

    @Transactional
    public BookingDtos.BookingResponse completeBooking(UUID bookingId, BookingDtos.BookingReturnRequest request, User actor) {
        Booking booking = findEntity(bookingId);
        boolean ownerOrAdmin = booking.getAsset().getOwner().getId().equals(actor.getId()) || actor.getRoles().stream().anyMatch(role -> role.name().equals("ADMIN"));
        if (!ownerOrAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the owner or admin can close a booking");
        }

        booking.setReturnedOnTime(request.returnedOnTime());
        booking.setDisputeRaised(request.disputeRaised());
        booking.setReturnConditionNotes(request.returnConditionNotes());
        booking.setStatus(request.disputeRaised() ? BookingStatus.DISPUTED : BookingStatus.COMPLETED);
        Booking saved = bookingRepository.save(booking);
        paymentService.settleReturn(saved, request.damaged());
        auditLogService.log("Booking", saved.getId().toString(), "RETURN_PROCESSED", "Return processed with damage=" + request.damaged());
        trustScoreService.recalculate(saved.getRenter());
        publishCalendar(saved);
        return toResponse(saved);
    }

    public BookingDtos.BookingAvailabilityResponse getAvailability(UUID assetId) {
        List<BookingDtos.CalendarEventResponse> events = bookingRepository.findByAssetId(assetId).stream()
            .filter(booking -> booking.getStatus() != BookingStatus.CANCELLED)
            .map(booking -> new BookingDtos.CalendarEventResponse(
                booking.getStatus().name(),
                booking.getStartDate(),
                booking.getEndDate().plusDays(1),
                booking.getStatus().name()
            )).toList();
        return new BookingDtos.BookingAvailabilityResponse(assetId, events);
    }

    private BookingDtos.BookingResponse toResponse(Booking booking) {
        return new BookingDtos.BookingResponse(
            booking.getId(),
            booking.getAsset().getId(),
            booking.getAsset().getName(),
            booking.getRenter().getId(),
            booking.getRenter().getFullName(),
            booking.getStartDate(),
            booking.getEndDate(),
            booking.getStatus(),
            booking.getBookingAmount(),
            booking.getDepositAmount(),
            booking.isReturnedOnTime(),
            booking.isDisputeRaised(),
            booking.getReturnConditionNotes()
        );
    }

    private void publishCalendar(Booking booking) {
        messagingTemplate.convertAndSend("/topic/assets/" + booking.getAsset().getId() + "/availability",
            getAvailability(booking.getAsset().getId()));
    }
}
