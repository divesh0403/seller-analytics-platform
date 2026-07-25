package com.divesh.mcp.integration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ops endpoint to exercise the resilience-guarded outbound notification path.
 * When the downstream is unreachable, the circuit breaker / retry / fallback
 * kick in and this returns {@code delivered=false} rather than an error —
 * demonstrating graceful degradation.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "Outbound seller-notification gateway (resilience-guarded)")
public class NotificationController {

    private final SellerNotificationGateway gateway;

    public NotificationController(SellerNotificationGateway gateway) {
        this.gateway = gateway;
    }

    @PostMapping("/test")
    @Operation(summary = "Send a test notification through the resilience-guarded gateway")
    public NotificationResult test(@RequestBody(required = false) SellerNotification notification) {
        SellerNotification payload = (notification != null)
                ? notification
                : new SellerNotification("demo-seller", "TEST", "connectivity check");
        return gateway.send(payload);
    }
}
