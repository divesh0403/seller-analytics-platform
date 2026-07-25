package com.divesh.mcp.integration;

/**
 * A best-effort outbound notification to a seller (e.g. "payout generated").
 */
public record SellerNotification(String sellerId, String event, String message) {
}
