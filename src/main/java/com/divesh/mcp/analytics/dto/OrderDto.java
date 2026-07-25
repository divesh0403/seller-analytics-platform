package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.OrderStatus;
import com.divesh.mcp.analytics.enums.PaymentMode;
import com.divesh.mcp.analytics.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderDto(
        UUID id,
        String orderNumber,
        String shipmentNumber,
        UUID customerId,
        UUID sellerId,
        OrderStatus status,
        PaymentMode paymentMode,
        PaymentStatus paymentStatus,
        BigDecimal orderValue,
        BigDecimal discount,
        String coupon,
        BigDecimal shippingCharge,
        BigDecimal tax,
        BigDecimal commission,
        BigDecimal reward,
        BigDecimal totalAmount,
        Instant placedAt
) {
}
