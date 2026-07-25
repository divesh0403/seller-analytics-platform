package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.PayoutStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PayoutRequest(
        @NotNull UUID sellerId,
        @NotNull @PositiveOrZero BigDecimal amount,
        @NotNull PayoutStatus status,
        LocalDate periodStart,
        LocalDate periodEnd,
        Instant processedAt
) {
}
