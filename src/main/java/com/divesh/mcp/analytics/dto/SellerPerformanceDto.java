package com.divesh.mcp.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SellerPerformanceDto(
        UUID id,
        UUID sellerId,
        LocalDate periodStart,
        LocalDate periodEnd,
        BigDecimal totalSales,
        int totalOrders,
        int cancelledOrders,
        BigDecimal returnRate,
        BigDecimal averageRating
) {
}
