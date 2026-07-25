package com.divesh.mcp.config;

import com.divesh.mcp.events.EventTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Declares the event topics and the consumer error strategy: on a processing or
 * deserialization failure the record is retried (2 attempts, 1s apart) and then
 * published to a {@code <topic>.DLT} dead-letter topic. Spring Boot's Kafka
 * auto-configuration wires this {@link DefaultErrorHandler} into the listener
 * container factory automatically because it is a {@code CommonErrorHandler} bean.
 */
@Configuration
public class KafkaConfig {

    private static NewTopic topic(String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic orderCreatedTopic() {
        return topic(EventTopics.ORDER_CREATED);
    }

    @Bean
    public NewTopic shipmentDispatchedTopic() {
        return topic(EventTopics.SHIPMENT_DISPATCHED);
    }

    @Bean
    public NewTopic shipmentDeliveredTopic() {
        return topic(EventTopics.SHIPMENT_DELIVERED);
    }

    @Bean
    public NewTopic rewardCalculatedTopic() {
        return topic(EventTopics.REWARD_CALCULATED);
    }

    @Bean
    public NewTopic payoutGeneratedTopic() {
        return topic(EventTopics.PAYOUT_GENERATED);
    }

    @Bean
    public NewTopic sellerTierUpdatedTopic() {
        return topic(EventTopics.SELLER_TIER_UPDATED);
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L));
    }
}
