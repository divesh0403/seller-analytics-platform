package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.AuditLog;
import com.divesh.mcp.analytics.enums.AuditAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    List<AuditLog> findByEntityName(String entityName);

    List<AuditLog> findByAction(AuditAction action);

    List<AuditLog> findByEntityId(UUID entityId);
}
