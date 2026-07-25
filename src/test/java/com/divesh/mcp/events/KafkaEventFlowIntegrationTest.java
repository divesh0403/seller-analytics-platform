package com.divesh.mcp.events;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end publish/consume against an in-process broker (no Docker). Proves
 * that Spring Boot 4 Kafka auto-configuration, the {@link DomainEventPublisher}
 * and JSON (de)serialization actually work together.
 */
@SpringBootTest(classes = KafkaEventFlowIntegrationTest.TestApp.class)
@EmbeddedKafka(partitions = 1, topics = EventTopics.ORDER_CREATED,
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@DisabledIf(value = "jacocoAgentOnModernJdk",
        disabledReason = "The JaCoCo agent cannot instrument the JDK 24+ classes the embedded Kafka "
                + "broker loads (ASM 'Unsupported class file major version'). This test runs in CI "
                + "(JDK 21) and locally with -Djacoco.skip=true.")
class KafkaEventFlowIntegrationTest {

    /**
     * True only in the incompatible combination: a JaCoCo agent attached while
     * running on JDK 24+. In that case the embedded broker fails to start, so we
     * skip rather than fail the build.
     */
    static boolean jacocoAgentOnModernJdk() {
        boolean jacocoAttached = java.lang.management.ManagementFactory.getRuntimeMXBean()
                .getInputArguments().stream().anyMatch(arg -> arg.contains("jacoco"));
        return jacocoAttached && Runtime.version().feature() >= 24;
    }

    @SpringBootConfiguration
    @Import({KafkaAutoConfiguration.class, DomainEventPublisher.class})
    static class TestApp {
    }

    @Autowired
    private DomainEventPublisher publisher;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Test
    void publishesAndConsumesOrderCreated() {
        JsonDeserializer<OrderCreatedEvent> valueDeserializer =
                new JsonDeserializer<>(OrderCreatedEvent.class);
        valueDeserializer.addTrustedPackages("com.divesh.mcp.events");

        // Manual partition assignment avoids consumer-group coordinator election,
        // which is racy on a freshly-started single-node embedded broker.
        Map<String, Object> consumerProps =
                KafkaTestUtils.consumerProps("test-consumer", "false", embeddedKafka);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (Consumer<String, OrderCreatedEvent> consumer =
                     new DefaultKafkaConsumerFactory<>(consumerProps,
                             new StringDeserializer(), valueDeserializer).createConsumer()) {
            TopicPartition partition = new TopicPartition(EventTopics.ORDER_CREATED, 0);
            consumer.assign(List.of(partition));
            consumer.seekToBeginning(List.of(partition));

            OrderCreatedEvent sent = new OrderCreatedEvent(
                    "order-1", "ORD-0001", "seller-9", new BigDecimal("1234.50"), Instant.now());
            publisher.orderCreated(sent);

            ConsumerRecord<String, OrderCreatedEvent> record =
                    KafkaTestUtils.getSingleRecord(consumer, EventTopics.ORDER_CREATED, Duration.ofSeconds(20));

            assertThat(record.key()).isEqualTo("order-1");
            assertThat(record.value().orderNumber()).isEqualTo("ORD-0001");
            assertThat(record.value().sellerId()).isEqualTo("seller-9");
            assertThat(record.value().totalAmount()).isEqualByComparingTo("1234.50");
        }
    }
}
