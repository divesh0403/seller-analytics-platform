package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One-to-one performance record for a seller (sales, orders, ratings, returns).
 */
@Entity
@Table(name = "seller_performance", indexes = {
        @Index(name = "ux_seller_performance_seller", columnList = "seller_id", unique = true),
        @Index(name = "ix_seller_performance_period", columnList = "period_start")
})
@Getter
@Setter
@NoArgsConstructor
public class SellerPerformance extends BaseEntity {

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false, unique = true)
    private Seller seller;

    @Column(name = "period_start")
    private LocalDate periodStart;

    @Column(name = "period_end")
    private LocalDate periodEnd;

    @NotNull
    @Column(name = "total_sales", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalSales;

    @Min(0)
    @Column(name = "total_orders", nullable = false)
    private int totalOrders;

    @Min(0)
    @Column(name = "cancelled_orders", nullable = false)
    private int cancelledOrders;

    @Column(name = "return_rate", precision = 5, scale = 2)
    private BigDecimal returnRate;

    @Column(name = "average_rating", precision = 3, scale = 2)
    private BigDecimal averageRating;
}
