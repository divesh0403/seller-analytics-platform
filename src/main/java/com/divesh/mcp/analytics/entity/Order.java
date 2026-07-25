package com.divesh.mcp.analytics.entity;
import com.divesh.mcp.common.BaseEntity;

import com.divesh.mcp.analytics.enums.OrderStatus;
import com.divesh.mcp.analytics.enums.PaymentMode;
import com.divesh.mcp.analytics.enums.PaymentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "ux_orders_number", columnList = "order_number", unique = true),
        @Index(name = "ix_orders_customer", columnList = "customer_id"),
        @Index(name = "ix_orders_seller", columnList = "seller_id"),
        @Index(name = "ix_orders_status", columnList = "status"),
        @Index(name = "ix_orders_placed_at", columnList = "placed_at"),
        @Index(name = "ix_orders_shipment_number", columnList = "shipment_number"),
        @Index(name = "ix_orders_seller_status", columnList = "seller_id, status"),
        @Index(name = "ix_orders_seller_placed", columnList = "seller_id, placed_at")
})
@Getter
@Setter
@NoArgsConstructor
public class Order extends BaseEntity {

    @NotBlank
    @Column(name = "order_number", nullable = false, unique = true, length = 40)
    private String orderNumber;

    /**
     * Denormalized copy of the shipment's tracking number for fast lookup.
     * The authoritative value lives on {@link Shipment#getTrackingNumber()}.
     */
    @Column(name = "shipment_number", length = 60)
    private String shipmentNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false, length = 20)
    private PaymentMode paymentMode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus;

    @NotNull
    @PositiveOrZero
    @Column(name = "order_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal orderValue;

    @PositiveOrZero
    @Column(name = "discount", precision = 15, scale = 2)
    private BigDecimal discount;

    @Column(name = "coupon", length = 40)
    private String coupon;

    @PositiveOrZero
    @Column(name = "shipping_charge", precision = 15, scale = 2)
    private BigDecimal shippingCharge;

    @PositiveOrZero
    @Column(name = "tax", precision = 15, scale = 2)
    private BigDecimal tax;

    @PositiveOrZero
    @Column(name = "commission", precision = 15, scale = 2)
    private BigDecimal commission;

    @PositiveOrZero
    @Column(name = "reward", precision = 15, scale = 2)
    private BigDecimal reward;

    @NotNull
    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "placed_at")
    private Instant placedAt;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY)
    private Shipment shipment;
}
