package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Settlement;
import com.divesh.mcp.analytics.enums.SettlementStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {

    Optional<Settlement> findBySettlementNumber(String settlementNumber);

    List<Settlement> findBySellerId(UUID sellerId);

    List<Settlement> findByPayoutId(UUID payoutId);

    List<Settlement> findByStatus(SettlementStatus status);
}
