package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.SellerPerformance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SellerPerformanceRepository extends JpaRepository<SellerPerformance, UUID> {

    Optional<SellerPerformance> findBySellerId(UUID sellerId);
}
