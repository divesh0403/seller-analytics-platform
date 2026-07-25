package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.ShipmentStatus;
import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "shipments", indexes = {
        @Index(name = "ux_shipments_tracking", columnList = "tracking_number", unique = true),
        @Index(name = "ux_shipments_shipment_number", columnList = "shipment_number", unique = true),
        @Index(name = "ux_shipments_order", columnList = "order_id", unique = true),
        @Index(name = "ix_shipments_status", columnList = "status"),
        @Index(name = "ix_shipments_warehouse", columnList = "warehouse_id"),
        @Index(name = "ix_shipments_courier", columnList = "courier_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Shipment extends BaseEntity {

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courier_id")
    private CourierPartner courier;

    @Column(name = "shipment_number", unique = true, length = 60)
    private String shipmentNumber;

    /** Air waybill / carrier tracking number (the AWB). */
    @NotBlank
    @Column(name = "tracking_number", nullable = false, unique = true, length = 60)
    private String trackingNumber;

    /** Free-text carrier name; retained alongside the CourierPartner relationship. */
    @Column(name = "carrier", length = 80)
    private String carrier;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ShipmentStatus status;

    @Embedded
    private Dimensions dimensions;

    @PositiveOrZero
    @Column(name = "weight_kg", precision = 8, scale = 2)
    private BigDecimal weight;

    /** Dispatch date/time. */
    @Column(name = "shipped_at")
    private Instant shippedAt;

    /** Actual delivery date/time. */
    @Column(name = "delivered_at")
    private Instant deliveredAt;

    /** Estimated delivery date (EDD). */
    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;

    /** Promised delivery date. */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;
}
