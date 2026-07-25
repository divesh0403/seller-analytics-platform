package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.CustomerStatus;
import com.divesh.mcp.analytics.enums.MembershipTier;
import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers", indexes = {
        @Index(name = "ux_customers_email", columnList = "email", unique = true),
        @Index(name = "ix_customers_status", columnList = "status"),
        @Index(name = "ix_customers_membership", columnList = "membership")
})
@Getter
@Setter
@NoArgsConstructor
public class Customer extends BaseEntity {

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
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CustomerStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "membership", nullable = false, length = 20)
    private MembershipTier membership;

    @Column(name = "preferred_language", length = 50)
    private String preferredLanguage;

    @NotNull
    @PositiveOrZero
    @Column(name = "wallet_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal walletBalance;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<CustomerAddress> addresses = new ArrayList<>();
}
