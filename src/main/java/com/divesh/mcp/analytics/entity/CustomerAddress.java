package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.AddressType;
import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Postal address for a customer. Modeled on {@link SellerAddress}; reuses the
 * shared {@link AddressType} enum.
 */
@Entity
@Table(name = "customer_addresses", indexes = {
        @Index(name = "ix_customer_addresses_customer", columnList = "customer_id")
})
@Getter
@Setter
@NoArgsConstructor
public class CustomerAddress extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private AddressType type;

    @NotBlank
    @Column(name = "line1", nullable = false, length = 200)
    private String line1;

    @Column(name = "line2", length = 200)
    private String line2;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "postal_code", length = 20)
    private String postalCode;
}
