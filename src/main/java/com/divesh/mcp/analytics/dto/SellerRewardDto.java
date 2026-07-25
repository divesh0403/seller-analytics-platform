package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.RewardType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record SellerRewardDto(
        UUID id,
        UUID sellerId,
        RewardType type,
        BigDecimal amount,
        BigDecimal rewardPercentage,
        String campaign,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        String description,
        Instant awardedAt
) {
}
