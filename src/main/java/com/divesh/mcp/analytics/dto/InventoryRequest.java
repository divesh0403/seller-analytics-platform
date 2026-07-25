package com.divesh.mcp.analytics.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record InventoryRequest(
        @NotNull UUID productId,
        @NotNull UUID warehouseId,
        @Min(0) int stock,
        @Min(0) int reservedStock,
        @Min(0) int availableStock
) {
}
