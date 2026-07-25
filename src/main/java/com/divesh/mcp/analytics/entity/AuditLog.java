package com.divesh.mcp.analytics.entity;
import com.divesh.mcp.common.BaseEntity;

import com.divesh.mcp.analytics.enums.AuditAction;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Append-only audit trail. Extends {@link BaseEntity} (no optimistic locking):
 * rows are inserted, never updated.
 */
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "ix_audit_logs_entity_name", columnList = "entity_name"),
        @Index(name = "ix_audit_logs_entity_id", columnList = "entity_id"),
        @Index(name = "ix_audit_logs_action", columnList = "action"),
        @Index(name = "ix_audit_logs_created_at", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
public class AuditLog extends BaseEntity {

    @NotBlank
    @Column(name = "entity_name", nullable = false, length = 100)
    private String entityName;

    @Column(name = "entity_id")
    private UUID entityId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 20)
    private AuditAction action;

    @Column(name = "performed_by", length = 120)
    private String performedBy;

    @Column(name = "details", length = 1000)
    private String details;
}
