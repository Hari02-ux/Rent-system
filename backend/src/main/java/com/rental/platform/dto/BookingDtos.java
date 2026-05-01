package com.rental.platform.dto;

import com.rental.platform.model.BookingStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class BookingDtos {
    public record BookingRequest(
        @NotNull UUID assetId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
    ) {}

    public record BookingReturnRequest(
        boolean returnedOnTime,
        boolean damaged,
        boolean disputeRaised,
        String returnConditionNotes
    ) {}

    public record BookingResponse(
        UUID id,
        UUID assetId,
        String assetName,
        UUID renterId,
        String renterName,
        LocalDate startDate,
        LocalDate endDate,
        BookingStatus status,
        BigDecimal bookingAmount,
        BigDecimal depositAmount,
        boolean returnedOnTime,
        boolean disputeRaised,
        String returnConditionNotes
    ) {}

    public record CalendarEventResponse(
        String title,
        LocalDate start,
        LocalDate end,
        String status
    ) {}

    public record BookingAvailabilityResponse(
        UUID assetId,
        List<CalendarEventResponse> events
    ) {}
}
