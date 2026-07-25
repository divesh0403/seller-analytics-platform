package com.divesh.mcp.events;

import java.math.BigDecimal;
import java.time.Instant;

public record PayoutGeneratedEvent(
        String payoutId,
        String sellerId,
        BigDecimal amount,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String aggregateId() {
        return payoutId;
    }
}
