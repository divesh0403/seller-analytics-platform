package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Stock record for a product (one-to-one with {@link Product}).
 */
@Entity
@Table(name = "inventory", indexes = {
        @Index(name = "ux_inventory_product", columnList = "product_id", unique = true),
        @Index(name = "ix_inventory_warehouse", columnList = "warehouse_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Inventory extends BaseEntity {

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Min(0)
    @Column(name = "stock", nullable = false)
    private int stock;

    @Min(0)
    @Column(name = "reserved_stock", nullable = false)
    private int reservedStock;

    @Min(0)
    @Column(name = "available_stock", nullable = false)
    private int availableStock;
}
