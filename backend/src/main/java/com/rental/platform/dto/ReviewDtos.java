package com.rental.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class ReviewDtos {
    public record ReviewRequest(
        @NotNull UUID bookingId,
        @NotNull UUID reviewedUserId,
        UUID assetId,
        @Min(1) @Max(5) Integer rating,
        @NotBlank String comment
    ) {}

    public record ReviewResponse(
        UUID id,
        Integer rating,
        String comment,
        String reviewerName,
        String reviewedUserName
    ) {}
}
