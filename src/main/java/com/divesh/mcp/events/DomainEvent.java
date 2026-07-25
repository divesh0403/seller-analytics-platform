package com.divesh.mcp.events;

/**
 * Marker for domain events published to Kafka. {@link #aggregateId()} is used as
 * the partition key so all events for one aggregate stay ordered.
 */
public interface DomainEvent {
    String aggregateId();
}
