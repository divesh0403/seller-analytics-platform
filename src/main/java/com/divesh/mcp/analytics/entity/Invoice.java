package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.InvoiceStatus;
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
@Table(name = "invoices", indexes = {
        @Index(name = "ux_invoices_number", columnList = "invoice_number", unique = true),
        @Index(name = "ix_invoices_seller", columnList = "seller_id"),
        @Index(name = "ix_invoices_order", columnList = "order_id"),
        @Index(name = "ix_invoices_status", columnList = "status"),
        @Index(name = "ix_invoices_date", columnList = "invoice_date")
})
@Getter
@Setter
@NoArgsConstructor
public class Invoice extends BaseEntity {

    @NotBlank
    @Column(name = "invoice_number", nullable = false, unique = true, length = 40)
    private String invoiceNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @NotNull
    @PositiveOrZero
    @Column(name = "gross_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal grossAmount;

    @NotNull
    @PositiveOrZero
    @Column(name = "net_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal netAmount;

    @PositiveOrZero
    @Column(name = "tds", precision = 15, scale = 2)
    private BigDecimal tds;

    @PositiveOrZero
    @Column(name = "gst", precision = 15, scale = 2)
    private BigDecimal gst;

    @PositiveOrZero
    @Column(name = "cgst", precision = 15, scale = 2)
    private BigDecimal cgst;

    @PositiveOrZero
    @Column(name = "sgst", precision = 15, scale = 2)
    private BigDecimal sgst;

    @PositiveOrZero
    @Column(name = "igst", precision = 15, scale = 2)
    private BigDecimal igst;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private InvoiceStatus status;

    @NotNull
    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;
}
