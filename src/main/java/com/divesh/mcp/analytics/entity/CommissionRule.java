package com.divesh.mcp.analytics.entity;
import com.divesh.mcp.common.BaseEntity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Analytics commission rule. Named {@code AnalyticsCommissionRule} at the JPA
 * level to coexist with the legacy {@code com.divesh.mcp.model.CommissionRule}
 * (table {@code commission_rule}); this one maps to {@code commission_rules}.
 */
@Entity(name = "AnalyticsCommissionRule")
@Table(name = "commission_rules", indexes = {
        @Index(name = "ix_commission_rules_category_tier", columnList = "category_id, tier_id")
})
@Getter
@Setter
@NoArgsConstructor
public class CommissionRule extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private SellerTier tier;

    @NotNull
    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionRate;

    @NotNull
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "active", nullable = false)
    private boolean active;
}
