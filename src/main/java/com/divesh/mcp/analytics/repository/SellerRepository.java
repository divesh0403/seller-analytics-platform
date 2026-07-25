package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Seller;
import com.divesh.mcp.analytics.enums.SellerStatus;
import com.divesh.mcp.analytics.enums.TierLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SellerRepository extends JpaRepository<Seller, UUID>, JpaSpecificationExecutor<Seller> {

    Optional<Seller> findBySellerCode(String sellerCode);

    Optional<Seller> findByEmail(String email);

    Optional<Seller> findByGstNumber(String gstNumber);

    Optional<Seller> findByPanNumber(String panNumber);

    List<Seller> findByStatus(SellerStatus status);

    List<Seller> findByTierName(TierLevel tierName);
}
