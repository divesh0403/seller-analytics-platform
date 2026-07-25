package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.RewardType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record RewardRequest(
        @NotNull UUID sellerId,
        @NotNull RewardType type,
        @PositiveOrZero BigDecimal amount,
        @PositiveOrZero BigDecimal rewardPercentage,
        String campaign,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        String description,
        Instant awardedAt
) {
}
