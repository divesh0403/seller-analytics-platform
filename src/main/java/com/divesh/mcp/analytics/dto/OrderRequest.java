package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.OrderStatus;
import com.divesh.mcp.analytics.enums.PaymentMode;
import com.divesh.mcp.analytics.enums.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderRequest(
        @NotBlank String orderNumber,
        String shipmentNumber,
        @NotNull UUID customerId,
        @NotNull UUID sellerId,
        @NotNull OrderStatus status,
        @NotNull PaymentMode paymentMode,
        @NotNull PaymentStatus paymentStatus,
        @NotNull @PositiveOrZero BigDecimal orderValue,
        @PositiveOrZero BigDecimal discount,
        String coupon,
        @PositiveOrZero BigDecimal shippingCharge,
        @PositiveOrZero BigDecimal tax,
        @PositiveOrZero BigDecimal commission,
        @PositiveOrZero BigDecimal reward,
        @NotNull BigDecimal totalAmount,
        Instant placedAt
) {
}
