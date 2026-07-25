package com.divesh.mcp.analytics.dto;

import java.util.UUID;

public record CategoryDto(
        UUID id,
        String name,
        String description,
        UUID parentId
) {
}
