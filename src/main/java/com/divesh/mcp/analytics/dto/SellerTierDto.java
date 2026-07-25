package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.TierLevel;

import java.math.BigDecimal;
import java.util.UUID;

public record SellerTierDto(
        UUID id,
        TierLevel name,
        String description,
        BigDecimal minMonthlySales,
        BigDecimal commissionDiscountRate
) {
}
