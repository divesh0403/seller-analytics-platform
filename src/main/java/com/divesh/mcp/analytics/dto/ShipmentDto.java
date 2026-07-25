package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.ShipmentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ShipmentDto(
        UUID id,
        UUID orderId,
        UUID warehouseId,
        UUID courierId,
        String shipmentNumber,
        String trackingNumber,
        String carrier,
        ShipmentStatus status,
        DimensionsDto dimensions,
        BigDecimal weight,
        Instant shippedAt,
        Instant deliveredAt,
        LocalDate estimatedDeliveryDate,
        LocalDate deliveryDate
) {
}
