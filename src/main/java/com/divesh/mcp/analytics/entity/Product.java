package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.ProductStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "ux_products_sku", columnList = "sku", unique = true),
        @Index(name = "ix_products_seller", columnList = "seller_id"),
        @Index(name = "ix_products_category", columnList = "category_id"),
        @Index(name = "ix_products_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
public class Product extends VersionedEntity {

    @NotBlank
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @NotBlank
    @Column(name = "sku", nullable = false, unique = true, length = 60)
    private String sku;

    @Column(name = "description", length = 1000)
    private String description;

    @NotNull
    @Positive
    @Column(name = "price", nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductStatus status;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private List<Inventory> inventories = new ArrayList<>();
}
