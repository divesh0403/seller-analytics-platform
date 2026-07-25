package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.ProductStatus;
import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "ux_products_sku", columnList = "sku", unique = true),
        @Index(name = "ix_products_upc", columnList = "upc"),
        @Index(name = "ix_products_ean", columnList = "ean"),
        @Index(name = "ix_products_seller", columnList = "seller_id"),
        @Index(name = "ix_products_category", columnList = "category_id"),
        @Index(name = "ix_products_sub_category", columnList = "sub_category_id"),
        @Index(name = "ix_products_brand", columnList = "brand_id"),
        @Index(name = "ix_products_status", columnList = "status"),
        @Index(name = "ix_products_seller_status", columnList = "seller_id, status")
})
@Getter
@Setter
@NoArgsConstructor
public class Product extends BaseEntity {

    @NotBlank
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @NotBlank
    @Column(name = "sku", nullable = false, unique = true, length = 60)
    private String sku;

    @Column(name = "upc", length = 20)
    private String upc;

    @Column(name = "ean", length = 20)
    private String ean;

    @Column(name = "description", length = 1000)
    private String description;

    @Embedded
    private Dimensions dimensions;

    @PositiveOrZero
    @Column(name = "weight_kg", precision = 8, scale = 2)
    private BigDecimal weight;

    @Column(name = "hsn", length = 15)
    private String hsn;

    @PositiveOrZero
    @Column(name = "gst_rate", precision = 5, scale = 2)
    private BigDecimal gst;

    @NotNull
    @Positive
    @Column(name = "mrp", nullable = false, precision = 15, scale = 2)
    private BigDecimal mrp;

    @NotNull
    @Positive
    @Column(name = "selling_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal sellingPrice;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_category_id")
    private Category subCategory;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @OneToOne(mappedBy = "product", fetch = FetchType.LAZY)
    private Inventory inventory;
}
