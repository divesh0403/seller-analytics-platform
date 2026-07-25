package com.divesh.mcp.analytics.dto;

public record ShipmentDelayDto(String courier, Long totalShipments, Long delayedShipments) {
}
