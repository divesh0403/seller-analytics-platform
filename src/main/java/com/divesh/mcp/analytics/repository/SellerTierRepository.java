package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.SellerTier;
import com.divesh.mcp.analytics.enums.TierLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SellerTierRepository extends JpaRepository<SellerTier, UUID> {

    Optional<SellerTier> findByName(TierLevel name);
}
