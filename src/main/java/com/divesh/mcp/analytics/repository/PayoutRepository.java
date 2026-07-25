package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Payout;
import com.divesh.mcp.analytics.enums.PayoutStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface PayoutRepository extends JpaRepository<Payout, UUID>, JpaSpecificationExecutor<Payout> {

    List<Payout> findBySellerId(UUID sellerId);

    List<Payout> findByStatus(PayoutStatus status);
}
