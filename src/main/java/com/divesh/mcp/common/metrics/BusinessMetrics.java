package com.divesh.mcp.common.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Custom business counters exported via Micrometer/Prometheus. Names use dot
 * notation and surface as {@code seller_mcp_*_total} in Prometheus.
 */
@Component
public class BusinessMetrics {

    private final Counter ordersCreated;
    private final Counter commissionCalculated;
    private final Counter payoutGenerated;
    private final Counter rewardProcessed;
    private final Counter analyticsExecuted;

    public BusinessMetrics(MeterRegistry registry) {
        this.ordersCreated = Counter.builder("seller_mcp.orders.created")
                .description("Number of orders created via the API").register(registry);
        this.commissionCalculated = Counter.builder("seller_mcp.commission.calculated")
                .description("Number of commission calculations performed").register(registry);
        this.payoutGenerated = Counter.builder("seller_mcp.payout.generated")
                .description("Number of payouts generated").register(registry);
        this.rewardProcessed = Counter.builder("seller_mcp.reward.processed")
                .description("Number of rewards processed").register(registry);
        this.analyticsExecuted = Counter.builder("seller_mcp.analytics.executed")
                .description("Number of analytics queries executed").register(registry);
    }

    public void ordersCreated() {
        ordersCreated.increment();
    }

    public void commissionCalculated() {
        commissionCalculated.increment();
    }

    public void payoutGenerated() {
        payoutGenerated.increment();
    }

    public void rewardProcessed() {
        rewardProcessed.increment();
    }

    public void analyticsExecuted() {
        analyticsExecuted.increment();
    }
}
