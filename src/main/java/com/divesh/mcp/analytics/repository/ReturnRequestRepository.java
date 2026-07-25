package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.ReturnRequest;
import com.divesh.mcp.analytics.enums.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, UUID> {

    List<ReturnRequest> findByStatus(ReturnStatus status);

    List<ReturnRequest> findByOrderItemId(UUID orderItemId);
}
