package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BrandRepository extends JpaRepository<Brand, UUID> {

    Optional<Brand> findByCode(String code);

    Optional<Brand> findByName(String name);
}
