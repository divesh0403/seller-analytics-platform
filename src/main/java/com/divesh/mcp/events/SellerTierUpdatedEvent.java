package com.divesh.mcp.events;

import java.time.Instant;

public record SellerTierUpdatedEvent(
        String sellerId,
        String previousTier,
        String newTier,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String aggregateId() {
        return sellerId;
    }
}
