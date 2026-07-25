package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.SellerStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sellers", indexes = {
        @Index(name = "ux_sellers_email", columnList = "email", unique = true),
        @Index(name = "ix_sellers_status", columnList = "status"),
        @Index(name = "ix_sellers_tier", columnList = "tier_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Seller extends VersionedEntity {

    @NotBlank
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @NotBlank
    @Email
    @Column(name = "email", nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private SellerTier tier;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SellerStatus status;

    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<SellerAddress> addresses = new ArrayList<>();

    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<Product> products = new ArrayList<>();

    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<SellerPerformance> performances = new ArrayList<>();
}
