package com.divesh.mcp.analytics.entity;
import com.divesh.mcp.common.BaseEntity;

import com.divesh.mcp.analytics.enums.TierLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Reference/lookup table describing each seller tier and its benefits.
 * The categorical level is the {@link TierLevel} enum; sellers reference a tier
 * row via {@code Seller.tier}.
 */
@Entity
@Table(name = "seller_tiers", indexes = {
        @Index(name = "ux_seller_tiers_name", columnList = "name", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
public class SellerTier extends BaseEntity {

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false, unique = true, length = 20)
    private TierLevel name;

    @Column(name = "description", length = 200)
    private String description;

    @NotNull
    @Column(name = "min_monthly_sales", nullable = false, precision = 15, scale = 2)
    private BigDecimal minMonthlySales;

    @NotNull
    @Column(name = "commission_discount_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionDiscountRate;
}
