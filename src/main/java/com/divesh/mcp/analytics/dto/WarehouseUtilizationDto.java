package com.divesh.mcp.analytics.dto;

import java.math.BigDecimal;

public record WarehouseUtilizationDto(String warehouseCode, String warehouseName,
                                      Integer capacity, BigDecimal usedStock,
                                      BigDecimal utilizationPct) {
}
