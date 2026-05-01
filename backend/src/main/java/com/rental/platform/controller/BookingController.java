package com.rental.platform.controller;

import com.rental.platform.dto.BookingDtos;
import com.rental.platform.service.BookingService;
import com.rental.platform.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    @GetMapping
    public List<BookingDtos.BookingResponse> myBookings(Authentication authentication) {
        return bookingService.listForUser(userService.getCurrentUser(authentication));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public List<BookingDtos.BookingResponse> ownerBookings(Authentication authentication) {
        return bookingService.listForOwner(userService.getCurrentUser(authentication));
    }

    @GetMapping("/availability/{assetId}")
    public BookingDtos.BookingAvailabilityResponse availability(@PathVariable UUID assetId) {
        return bookingService.getAvailability(assetId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RENTER','ADMIN')")
    public BookingDtos.BookingResponse create(@Valid @RequestBody BookingDtos.BookingRequest request,
                                              Authentication authentication) {
        return bookingService.createBooking(request, userService.getCurrentUser(authentication));
    }

    @PatchMapping("/{bookingId}/complete")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public BookingDtos.BookingResponse complete(@PathVariable UUID bookingId,
                                                @Valid @RequestBody BookingDtos.BookingReturnRequest request,
                                                Authentication authentication) {
        return bookingService.completeBooking(bookingId, request, userService.getCurrentUser(authentication));
    }
}
