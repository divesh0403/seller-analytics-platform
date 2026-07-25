package com.divesh.mcp.events;

import java.time.Instant;

public record ShipmentDispatchedEvent(
        String shipmentId,
        String awbNumber,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String aggregateId() {
        return shipmentId;
    }
}
