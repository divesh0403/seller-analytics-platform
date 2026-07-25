package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.ShipmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "shipments", indexes = {
        @Index(name = "ux_shipments_tracking", columnList = "tracking_number", unique = true),
        @Index(name = "ux_shipments_order", columnList = "order_id", unique = true),
        @Index(name = "ix_shipments_status", columnList = "status"),
        @Index(name = "ix_shipments_warehouse", columnList = "warehouse_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Shipment extends VersionedEntity {

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @NotBlank
    @Column(name = "tracking_number", nullable = false, unique = true, length = 60)
    private String trackingNumber;

    @Column(name = "carrier", length = 80)
    private String carrier;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ShipmentStatus status;

    @Column(name = "shipped_at")
    private Instant shippedAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;
}
