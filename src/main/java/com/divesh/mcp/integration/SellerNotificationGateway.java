package com.divesh.mcp.integration;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Outbound gateway to an external seller-notification service. This is exactly
 * the kind of flaky, out-of-process dependency resilience patterns exist for:
 *
 * <ul>
 *   <li>{@link Retry} — transient failures get a couple of quick re-attempts.</li>
 *   <li>{@link CircuitBreaker} — once the downstream is consistently failing the
 *       circuit opens and calls are shed immediately (via the fallback) instead
 *       of piling up latency on every request.</li>
 * </ul>
 *
 * The fallback degrades gracefully: the caller's core flow (e.g. generating a
 * payout) never fails just because the notification service is down.
 */
@Component
public class SellerNotificationGateway {

    public static final String INSTANCE = "sellerNotifications";

    private static final Logger log = LoggerFactory.getLogger(SellerNotificationGateway.class);

    private final RestClient restClient;

    public SellerNotificationGateway(
            @Value("${app.notifications.base-url:http://localhost:59999}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    // @Retry is the outermost aspect, so the fallback lives here: the call is
    // retried first and the fallback only fires once retries are exhausted (or
    // the circuit is open). Putting the fallback on the inner @CircuitBreaker
    // would swallow the failure before @Retry ever saw it.
    @Retry(name = INSTANCE, fallbackMethod = "sendFallback")
    @CircuitBreaker(name = INSTANCE)
    public NotificationResult send(SellerNotification notification) {
        restClient.post()
                .uri("/notifications")
                .body(notification)
                .retrieve()
                .toBodilessEntity();
        return NotificationResult.delivered(notification.sellerId());
    }

    /**
     * Invoked by Resilience4j when retries are exhausted or the circuit is open.
     * The signature mirrors {@link #send} with a trailing {@link Throwable}.
     */
    @SuppressWarnings("unused")
    private NotificationResult sendFallback(SellerNotification notification, Throwable throwable) {
        log.warn("Seller notification degraded for seller={} event={} cause={}: {}",
                notification.sellerId(), notification.event(),
                throwable.getClass().getSimpleName(), throwable.getMessage());
        return NotificationResult.degraded(notification.sellerId(), throwable.getClass().getSimpleName());
    }
}
