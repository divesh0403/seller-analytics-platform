package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.ReturnReason;
import com.divesh.mcp.analytics.enums.ReturnStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ReturnRequestDto(
        UUID id,
        UUID orderItemId,
        ReturnReason reason,
        ReturnStatus status,
        BigDecimal refundAmount,
        Instant requestedAt,
        Instant resolvedAt,
        String createdBy,
        String updatedBy
) {
}
