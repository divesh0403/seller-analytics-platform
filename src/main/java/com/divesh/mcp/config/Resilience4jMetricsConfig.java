package com.divesh.mcp.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.micrometer.tagged.TaggedCircuitBreakerMetrics;
import io.github.resilience4j.micrometer.tagged.TaggedRetryMetrics;
import io.github.resilience4j.retry.RetryRegistry;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

/**
 * Binds Resilience4j's circuit-breaker and retry registries to Micrometer so
 * their state/metrics surface on {@code /actuator/prometheus}. Resilience4j's
 * own metrics auto-configuration does not activate under Spring Boot 4, so we
 * wire the binding explicitly.
 */
@Configuration
public class Resilience4jMetricsConfig {

    public Resilience4jMetricsConfig(CircuitBreakerRegistry circuitBreakerRegistry,
                                     RetryRegistry retryRegistry,
                                     MeterRegistry meterRegistry) {
        TaggedCircuitBreakerMetrics.ofCircuitBreakerRegistry(circuitBreakerRegistry).bindTo(meterRegistry);
        TaggedRetryMetrics.ofRetryRegistry(retryRegistry).bindTo(meterRegistry);
    }
}
