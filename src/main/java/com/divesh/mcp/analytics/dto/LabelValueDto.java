package com.divesh.mcp.analytics.dto;

import java.math.BigDecimal;

public record LabelValueDto(String label, BigDecimal amount, Long count)
        implements java.io.Serializable {
}
