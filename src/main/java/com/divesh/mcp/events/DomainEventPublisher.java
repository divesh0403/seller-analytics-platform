package com.divesh.mcp.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes domain events to Kafka, keyed by aggregate id. Publishing is
 * best-effort and non-blocking: failures are logged via the send callback and
 * never propagate into the caller's transaction/request. (A short producer
 * {@code max.block.ms} keeps a broker outage from stalling the request thread.)
 */
@Component
public class DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(DomainEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public DomainEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String topic, DomainEvent event) {
        try {
            kafkaTemplate.send(topic, event.aggregateId(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Event publish failed topic={} key={}: {}",
                                    topic, event.aggregateId(), ex.getMessage());
                        } else {
                            log.debug("Published {} to {}", event.getClass().getSimpleName(), topic);
                        }
                    });
        } catch (Exception ex) {
            log.warn("Event publish rejected topic={} key={}: {}", topic, event.aggregateId(), ex.getMessage());
        }
    }

    public void orderCreated(OrderCreatedEvent event) {
        publish(EventTopics.ORDER_CREATED, event);
    }

    public void payoutGenerated(PayoutGeneratedEvent event) {
        publish(EventTopics.PAYOUT_GENERATED, event);
    }

    public void rewardCalculated(RewardCalculatedEvent event) {
        publish(EventTopics.REWARD_CALCULATED, event);
    }

    public void shipmentDispatched(ShipmentDispatchedEvent event) {
        publish(EventTopics.SHIPMENT_DISPATCHED, event);
    }

    public void shipmentDelivered(ShipmentDeliveredEvent event) {
        publish(EventTopics.SHIPMENT_DELIVERED, event);
    }

    public void sellerTierUpdated(SellerTierUpdatedEvent event) {
        publish(EventTopics.SELLER_TIER_UPDATED, event);
    }
}
