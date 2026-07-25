package com.divesh.mcp.analytics.dto;

import java.math.BigDecimal;

public record SellerPerformanceStatDto(String sellerName, BigDecimal totalSales,
                                       Integer totalOrders, BigDecimal averageRating,
                                       BigDecimal returnRate) {
}
