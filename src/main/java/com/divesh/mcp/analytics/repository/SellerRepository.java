package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Seller;
import com.divesh.mcp.analytics.enums.SellerStatus;
import com.divesh.mcp.analytics.enums.TierLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SellerRepository extends JpaRepository<Seller, UUID> {

    Optional<Seller> findByEmail(String email);

    List<Seller> findByStatus(SellerStatus status);

    List<Seller> findByTierName(TierLevel tierName);
}
