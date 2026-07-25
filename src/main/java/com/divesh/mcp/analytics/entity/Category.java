package com.divesh.mcp.analytics.entity;
import com.divesh.mcp.common.BaseEntity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories", indexes = {
        @Index(name = "ux_categories_name", columnList = "name", unique = true),
        @Index(name = "ix_categories_parent", columnList = "parent_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Category extends BaseEntity {

    @NotBlank
    @Column(name = "name", nullable = false, unique = true, length = 120)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    private List<Category> children = new ArrayList<>();

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    @BatchSize(size = 50)
    private List<Product> products = new ArrayList<>();
}
