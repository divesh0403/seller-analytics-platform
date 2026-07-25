package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.AuditAction;

import java.time.Instant;
import java.util.UUID;

public record AuditLogDto(
        UUID id,
        String entityName,
        UUID entityId,
        AuditAction action,
        String performedBy,
        String details,
        Instant createdAt
) {
}
