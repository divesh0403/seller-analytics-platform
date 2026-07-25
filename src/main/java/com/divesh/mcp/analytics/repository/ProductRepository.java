package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Product;
import com.divesh.mcp.analytics.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySku(String sku);

    List<Product> findByCategoryId(UUID categoryId);

    List<Product> findByBrandId(UUID brandId);

    @QueryHints(@QueryHint(name = org.hibernate.jpa.AvailableHints.HINT_READ_ONLY, value = "true"))
    List<Product> findByStatus(ProductStatus status);

    Page<Product> findBySellerId(UUID sellerId, Pageable pageable);
}
