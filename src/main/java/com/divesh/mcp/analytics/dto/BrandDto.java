package com.divesh.mcp.analytics.dto;

import java.util.UUID;

public record BrandDto(
        UUID id,
        String code,
        String name,
        String description,
        String country
) {
}
