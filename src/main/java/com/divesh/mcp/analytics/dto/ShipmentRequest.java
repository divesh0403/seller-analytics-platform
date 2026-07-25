package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.ShipmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ShipmentRequest(
        @NotNull UUID orderId,
        @NotNull UUID warehouseId,
        UUID courierId,
        String shipmentNumber,
        @NotBlank String trackingNumber,
        String carrier,
        @NotNull ShipmentStatus status,
        DimensionsDto dimensions,
        @PositiveOrZero BigDecimal weight,
        Instant shippedAt,
        Instant deliveredAt,
        LocalDate estimatedDeliveryDate,
        LocalDate deliveryDate
) {
}
