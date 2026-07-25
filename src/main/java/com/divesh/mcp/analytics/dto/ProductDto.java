package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.ProductStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductDto(
        UUID id,
        String name,
        String sku,
        String upc,
        String ean,
        String description,
        DimensionsDto dimensions,
        BigDecimal weight,
        String hsn,
        BigDecimal gst,
        BigDecimal mrp,
        BigDecimal sellingPrice,
        ProductStatus status,
        UUID sellerId,
        UUID categoryId,
        UUID subCategoryId,
        UUID brandId
) implements java.io.Serializable {
}
