package com.divesh.mcp.analytics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

/**
 * Base for mutable entities that require optimistic locking via {@code @Version}.
 * Append-only entities (e.g. {@code AuditLog}) extend {@link BaseEntity} instead.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class VersionedEntity extends BaseEntity {

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
