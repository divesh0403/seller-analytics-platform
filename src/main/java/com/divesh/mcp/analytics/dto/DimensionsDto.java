package com.divesh.mcp.analytics.dto;

import java.math.BigDecimal;

public record DimensionsDto(
        BigDecimal length,
        BigDecimal width,
        BigDecimal height
) implements java.io.Serializable {
}
