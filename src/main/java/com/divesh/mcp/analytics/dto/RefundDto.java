package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.RefundStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RefundDto(
        UUID id,
        UUID returnRequestId,
        UUID orderId,
        BigDecimal amount,
        String reason,
        RefundStatus status,
        String createdBy,
        String updatedBy,
        Instant processedAt
) {
}
