package com.divesh.mcp.analytics.dto;

import java.math.BigDecimal;

public record TrendPointDto(String period, BigDecimal amount, Long count) {
}
