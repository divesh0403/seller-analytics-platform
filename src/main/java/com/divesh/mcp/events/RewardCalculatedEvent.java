package com.divesh.mcp.events;

import java.math.BigDecimal;
import java.time.Instant;

public record RewardCalculatedEvent(
        String rewardId,
        String sellerId,
        BigDecimal amount,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String aggregateId() {
        return rewardId;
    }
}
