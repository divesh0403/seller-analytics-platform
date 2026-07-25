package com.divesh.mcp.analytics.entity;
import com.divesh.mcp.common.BaseEntity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "warehouses", indexes = {
        @Index(name = "ux_warehouses_code", columnList = "code", unique = true),
        @Index(name = "ix_warehouses_city", columnList = "city")
})
@Getter
@Setter
@NoArgsConstructor
public class Warehouse extends BaseEntity {

    @NotBlank
    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @NotBlank
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "country", length = 100)
    private String country;

    @Min(0)
    @Column(name = "capacity", nullable = false)
    private int capacity;

    @OneToMany(mappedBy = "warehouse", fetch = FetchType.LAZY)
    @BatchSize(size = 50)
    private List<Inventory> inventories = new ArrayList<>();

    @OneToMany(mappedBy = "warehouse", fetch = FetchType.LAZY)
    private List<Shipment> shipments = new ArrayList<>();
}
