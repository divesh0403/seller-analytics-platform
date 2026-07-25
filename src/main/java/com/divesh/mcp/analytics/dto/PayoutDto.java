package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.PayoutStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PayoutDto(
        UUID id,
        UUID sellerId,
        BigDecimal amount,
        PayoutStatus status,
        LocalDate periodStart,
        LocalDate periodEnd,
        Instant processedAt
) {
}
