package com.divesh.mcp.events;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreatedEvent(
        String orderId,
        String orderNumber,
        String sellerId,
        BigDecimal totalAmount,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String aggregateId() {
        return orderId;
    }
}
