package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.ProductStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
        @NotBlank String name,
        @NotBlank String sku,
        String upc,
        String ean,
        String description,
        DimensionsDto dimensions,
        @PositiveOrZero BigDecimal weight,
        String hsn,
        @PositiveOrZero BigDecimal gst,
        @NotNull @Positive BigDecimal mrp,
        @NotNull @Positive BigDecimal sellingPrice,
        @NotNull ProductStatus status,
        @NotNull UUID sellerId,
        @NotNull UUID categoryId,
        UUID subCategoryId,
        @NotNull UUID brandId
) {
}
