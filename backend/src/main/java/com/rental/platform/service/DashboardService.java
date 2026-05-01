package com.rental.platform.service;

import com.rental.platform.dto.DashboardDtos;
import com.rental.platform.model.BookingStatus;
import com.rental.platform.model.User;
import com.rental.platform.repository.AssetRepository;
import com.rental.platform.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AssetRepository assetRepository;
    private final BookingRepository bookingRepository;
    private final TrustScoreService trustScoreService;

    public DashboardDtos.DashboardResponse getDashboard(User user) {
        var trust = trustScoreService.recalculate(user);
        var bookings = bookingRepository.findByRenter(user);
        long disputes = bookings.stream().filter(booking -> booking.getStatus() == BookingStatus.DISPUTED).count();
        long activeBookings = bookings.stream()
            .filter(booking -> booking.getStatus() == BookingStatus.CONFIRMED || booking.getStatus() == BookingStatus.ACTIVE)
            .count();

        return new DashboardDtos.DashboardResponse(
            trust,
            assetRepository.findByOwner(user).size(),
            activeBookings,
            bookings.size(),
            disputes,
            List.of(
                "JWT-protected APIs",
                "Deposit penalty/refund workflow",
                "Envers-backed entity audit trail",
                "Conflict-aware booking calendar"
            )
        );
    }
}
