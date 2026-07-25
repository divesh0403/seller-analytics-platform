package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.NotificationChannel;
import com.divesh.mcp.analytics.enums.NotificationStatus;
import com.divesh.mcp.analytics.enums.Priority;

import java.time.Instant;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        UUID sellerId,
        String recipient,
        NotificationChannel channel,
        Priority priority,
        NotificationStatus status,
        String message,
        String createdBy,
        Instant sentAt
) {
}
