package com.divesh.mcp.analytics.repository.projection;

public interface ShipmentDelayView {
    String getCourier();
    Long getTotalShipments();
    Long getDelayedShipments();
}
