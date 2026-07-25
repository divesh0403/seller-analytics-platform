package com.divesh.mcp.analytics.dto;

public record LowInventoryDto(String sku, String productName, String warehouseCode,
                              Integer availableStock) {
}
