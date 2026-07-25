package com.divesh.mcp.analytics.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inventory",
        uniqueConstraints = @UniqueConstraint(
                name = "ux_inventory_product_warehouse",
                columnNames = {"product_id", "warehouse_id"}),
        indexes = {
                @Index(name = "ix_inventory_warehouse", columnList = "warehouse_id")
        })
@Getter
@Setter
@NoArgsConstructor
public class Inventory extends VersionedEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Min(0)
    @Column(name = "quantity_available", nullable = false)
    private int quantityAvailable;

    @Min(0)
    @Column(name = "quantity_reserved", nullable = false)
    private int quantityReserved;

    @Min(0)
    @Column(name = "reorder_level", nullable = false)
    private int reorderLevel;
}
