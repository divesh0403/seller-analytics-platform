package com.divesh.mcp.integration;

/**
 * Outcome of an outbound notification attempt. {@code delivered=false} means the
 * call was shed by the circuit breaker or exhausted its retries and hit the
 * fallback — the caller's own flow is unaffected.
 */
public record NotificationResult(String sellerId, boolean delivered, String detail) {

    public static NotificationResult delivered(String sellerId) {
        return new NotificationResult(sellerId, true, "delivered");
    }

    public static NotificationResult degraded(String sellerId, String detail) {
        return new NotificationResult(sellerId, false, detail);
    }
}
