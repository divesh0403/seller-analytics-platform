package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "brands", indexes = {
        @Index(name = "ux_brands_code", columnList = "code", unique = true),
        @Index(name = "ix_brands_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
public class Brand extends BaseEntity {

    @NotBlank
    @Column(name = "code", nullable = false, unique = true, length = 40)
    private String code;

    @NotBlank
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "country", length = 100)
    private String country;
}
