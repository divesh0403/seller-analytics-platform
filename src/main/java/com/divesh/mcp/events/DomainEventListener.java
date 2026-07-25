package com.divesh.mcp.events;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes the published domain events. In a real system these would trigger
 * downstream work (notifications, projections, settlements); here they log so
 * the flow is observable. Deserialization/processing failures are retried by
 * the {@code DefaultErrorHandler} and then routed to the {@code <topic>.DLT}
 * dead-letter topic, drained by {@link #onDeadLetter}.
 */
@Component
public class DomainEventListener {

    private static final Logger log = LoggerFactory.getLogger(DomainEventListener.class);

    @KafkaListener(topics = EventTopics.ORDER_CREATED, groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("OrderCreated consumed: order={} seller={} total={}",
                event.orderNumber(), event.sellerId(), event.totalAmount());
    }

    @KafkaListener(topics = EventTopics.PAYOUT_GENERATED, groupId = "${spring.kafka.consumer.group-id}")
    public void onPayoutGenerated(PayoutGeneratedEvent event) {
        log.info("PayoutGenerated consumed: payout={} seller={} amount={}",
                event.payoutId(), event.sellerId(), event.amount());
    }

    @KafkaListener(topics = EventTopics.REWARD_CALCULATED, groupId = "${spring.kafka.consumer.group-id}")
    public void onRewardCalculated(RewardCalculatedEvent event) {
        log.info("RewardCalculated consumed: reward={} seller={} amount={}",
                event.rewardId(), event.sellerId(), event.amount());
    }

    @KafkaListener(topics = EventTopics.SHIPMENT_DISPATCHED, groupId = "${spring.kafka.consumer.group-id}")
    public void onShipmentDispatched(ShipmentDispatchedEvent event) {
        log.info("ShipmentDispatched consumed: shipment={} awb={}", event.shipmentId(), event.awbNumber());
    }

    @KafkaListener(topics = EventTopics.SHIPMENT_DELIVERED, groupId = "${spring.kafka.consumer.group-id}")
    public void onShipmentDelivered(ShipmentDeliveredEvent event) {
        log.info("ShipmentDelivered consumed: shipment={}", event.shipmentId());
    }

    @KafkaListener(topics = EventTopics.SELLER_TIER_UPDATED, groupId = "${spring.kafka.consumer.group-id}")
    public void onSellerTierUpdated(SellerTierUpdatedEvent event) {
        log.info("SellerTierUpdated consumed: seller={} {} -> {}",
                event.sellerId(), event.previousTier(), event.newTier());
    }

    @KafkaListener(topics = {
            EventTopics.ORDER_CREATED + ".DLT",
            EventTopics.PAYOUT_GENERATED + ".DLT",
            EventTopics.REWARD_CALCULATED + ".DLT",
            EventTopics.SHIPMENT_DISPATCHED + ".DLT",
            EventTopics.SHIPMENT_DELIVERED + ".DLT",
            EventTopics.SELLER_TIER_UPDATED + ".DLT"
    }, groupId = "${spring.kafka.consumer.group-id}-dlt")
    public void onDeadLetter(ConsumerRecord<String, Object> record) {
        log.error("DEAD LETTER topic={} key={} value={}", record.topic(), record.key(), record.value());
    }
}
