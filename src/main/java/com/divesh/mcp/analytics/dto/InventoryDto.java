package com.divesh.mcp.analytics.dto;

import java.util.UUID;

public record InventoryDto(
        UUID id,
        UUID productId,
        UUID warehouseId,
        int stock,
        int reservedStock,
        int availableStock
) {
}
