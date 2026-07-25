package com.divesh.mcp.model;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "commission_rule")
public class CommissionRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SellerTier sellerTier;

    @Column(nullable = false)
    private double commissionRate;

    @Column(nullable = false)
    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    protected CommissionRule() {
        // Required by JPA
    }

    public CommissionRule(Category category,
                          SellerTier sellerTier,
                          double commissionRate,
                          LocalDate effectiveFrom,
                          LocalDate effectiveTo) {
        this.category = category;
        this.sellerTier = sellerTier;
        this.commissionRate = commissionRate;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public SellerTier getSellerTier() {
        return sellerTier;
    }

    public double getCommissionRate() {
        return commissionRate;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }
}