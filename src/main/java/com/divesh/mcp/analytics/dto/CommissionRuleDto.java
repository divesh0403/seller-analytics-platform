package com.divesh.mcp.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CommissionRuleDto(
        UUID id,
        UUID categoryId,
        UUID tierId,
        BigDecimal commissionRate,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        boolean active
) implements java.io.Serializable {
}
