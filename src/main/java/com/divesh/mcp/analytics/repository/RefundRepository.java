package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Refund;
import com.divesh.mcp.analytics.enums.RefundStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {

    List<Refund> findByReturnRequestId(UUID returnRequestId);

    List<Refund> findByStatus(RefundStatus status);
}
