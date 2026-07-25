package com.divesh.mcp.events;

/** Kafka topic names for the published domain events. */
public final class EventTopics {

    public static final String ORDER_CREATED = "order.created";
    public static final String SHIPMENT_DISPATCHED = "shipment.dispatched";
    public static final String SHIPMENT_DELIVERED = "shipment.delivered";
    public static final String REWARD_CALCULATED = "reward.calculated";
    public static final String PAYOUT_GENERATED = "payout.generated";
    public static final String SELLER_TIER_UPDATED = "seller.tier-updated";

    private EventTopics() {
    }
}
