package com.divesh.mcp.events;

import java.time.Instant;

public record ShipmentDeliveredEvent(
        String shipmentId,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String aggregateId() {
        return shipmentId;
    }
}
