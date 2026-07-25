package com.divesh.mcp.analytics.entity;
import com.divesh.mcp.common.BaseEntity;

import com.divesh.mcp.analytics.enums.PayoutStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "payouts", indexes = {
        @Index(name = "ix_payouts_seller", columnList = "seller_id"),
        @Index(name = "ix_payouts_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
public class Payout extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @NotNull
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PayoutStatus status;

    @Column(name = "period_start")
    private LocalDate periodStart;

    @Column(name = "period_end")
    private LocalDate periodEnd;

    @Column(name = "processed_at")
    private Instant processedAt;
}
