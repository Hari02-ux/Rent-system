package com.rental.platform.dto;

import com.rental.platform.model.AssetCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.UUID;

public class AssetDtos {
    public record AssetRequest(
        @NotBlank String name,
        @NotBlank String description,
        AssetCategory category,
        @DecimalMin("0.0") BigDecimal dailyRate,
        @DecimalMin("0.0") BigDecimal securityDeposit,
        @NotBlank String location,
        String conditionNotes,
        boolean available
    ) {}

    public record AssetResponse(
        UUID id,
        String name,
        String description,
        AssetCategory category,
        BigDecimal dailyRate,
        BigDecimal securityDeposit,
        String location,
        boolean available,
        String conditionNotes,
        UUID ownerId,
        String ownerName
    ) {}
}
