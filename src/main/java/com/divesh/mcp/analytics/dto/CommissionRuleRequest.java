package com.divesh.mcp.analytics.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CommissionRuleRequest(
        UUID categoryId,
        @NotNull UUID tierId,
        @NotNull @PositiveOrZero BigDecimal commissionRate,
        @NotNull LocalDate effectiveFrom,
        LocalDate effectiveTo,
        boolean active
) {
}
