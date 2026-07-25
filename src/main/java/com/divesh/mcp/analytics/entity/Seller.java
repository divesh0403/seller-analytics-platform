package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.BusinessType;
import com.divesh.mcp.analytics.enums.SellerStatus;
import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sellers", indexes = {
        @Index(name = "ux_sellers_seller_code", columnList = "seller_code", unique = true),
        @Index(name = "ux_sellers_email", columnList = "email", unique = true),
        @Index(name = "ux_sellers_gst_number", columnList = "gst_number", unique = true),
        @Index(name = "ux_sellers_pan_number", columnList = "pan_number", unique = true),
        @Index(name = "ix_sellers_status", columnList = "status"),
        @Index(name = "ix_sellers_tier", columnList = "tier_id"),
        @Index(name = "ix_sellers_city", columnList = "city")
})
@Getter
@Setter
@NoArgsConstructor
public class Seller extends BaseEntity {

    @NotBlank
    @Column(name = "seller_code", nullable = false, unique = true, length = 40)
    private String sellerCode;

    @NotBlank
    @Column(name = "seller_name", nullable = false, length = 180)
    private String sellerName;

    @NotBlank
    @Column(name = "legal_name", nullable = false, length = 200)
    private String legalName;

    @NotBlank
    @Email
    @Column(name = "email", nullable = false, unique = true, length = 180)
    private String email;

    @NotBlank
    @Pattern(regexp = "[6-9][0-9]{9}", message = "must be a valid 10-digit mobile number")
    @Column(name = "mobile", nullable = false, length = 15)
    private String mobile;

    @NotBlank
    @Pattern(regexp = "[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]",
            message = "must be a valid 15-character GSTIN")
    @Column(name = "gst_number", nullable = false, unique = true, length = 15)
    private String gstNumber;

    @NotBlank
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]", message = "must be a valid 10-character PAN")
    @Column(name = "pan_number", nullable = false, unique = true, length = 10)
    private String panNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false, length = 30)
    private BusinessType businessType;

    @NotNull
    @PastOrPresent
    @Column(name = "onboarding_date", nullable = false)
    private LocalDate onboardingDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SellerStatus status;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private SellerTier tier;

    @DecimalMin("0.0")
    @DecimalMax("5.0")
    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "warehouse_preference", length = 100)
    private String warehousePreference;

    @Column(name = "kyc_verified", nullable = false)
    private boolean kycVerified;

    @Column(name = "bank_verified", nullable = false)
    private boolean bankVerified;

    // Owned children: removed together with the seller.
    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<SellerAddress> addresses = new ArrayList<>();

    // Not owned: products outlive a seller-delete attempt, so deleting a seller
    // that still has products is correctly rejected (FK -> 409), never cascaded.
    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    @BatchSize(size = 50)
    private List<Product> products = new ArrayList<>();

    // Owned child: removed together with the seller.
    @OneToOne(mappedBy = "seller", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private SellerPerformance performance;
}
