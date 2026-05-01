package com.rental.platform.dto;

import java.util.List;

public class DashboardDtos {
    public record DashboardResponse(
        UserTrustSummary trust,
        long ownedAssets,
        long activeBookings,
        long totalBookings,
        long disputes,
        List<String> controls
    ) {}

    public record UserTrustSummary(
        Integer score,
        String level,
        double averageRating,
        int completedReturns,
        int lateReturns,
        int cancellations,
        int disputes
    ) {}
}
