package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.SettlementStatus;
import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "settlements", indexes = {
        @Index(name = "ux_settlements_number", columnList = "settlement_number", unique = true),
        @Index(name = "ix_settlements_seller", columnList = "seller_id"),
        @Index(name = "ix_settlements_payout", columnList = "payout_id"),
        @Index(name = "ix_settlements_status", columnList = "status"),
        @Index(name = "ix_settlements_date", columnList = "settlement_date")
})
@Getter
@Setter
@NoArgsConstructor
public class Settlement extends BaseEntity {

    @NotBlank
    @Column(name = "settlement_number", nullable = false, unique = true, length = 40)
    private String settlementNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payout_id")
    private Payout payout;

    @NotNull
    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;

    @NotNull
    @PositiveOrZero
    @Column(name = "gross_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal grossAmount;

    @NotNull
    @PositiveOrZero
    @Column(name = "net_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal netAmount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SettlementStatus status;
}
