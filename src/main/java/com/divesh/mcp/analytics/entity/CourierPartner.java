package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "courier_partners", indexes = {
        @Index(name = "ux_courier_partners_code", columnList = "code", unique = true),
        @Index(name = "ix_courier_partners_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
public class CourierPartner extends BaseEntity {

    @NotBlank
    @Column(name = "code", nullable = false, unique = true, length = 40)
    private String code;

    @NotBlank
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "contact_email", length = 150)
    private String contactEmail;

    @Column(name = "active", nullable = false)
    private boolean active;
}
