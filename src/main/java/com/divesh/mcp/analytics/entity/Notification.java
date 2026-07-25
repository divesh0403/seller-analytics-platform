package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.NotificationChannel;
import com.divesh.mcp.analytics.enums.NotificationStatus;
import com.divesh.mcp.analytics.enums.Priority;
import com.divesh.mcp.common.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "ix_notifications_seller", columnList = "seller_id"),
        @Index(name = "ix_notifications_status", columnList = "status"),
        @Index(name = "ix_notifications_channel", columnList = "channel"),
        @Index(name = "ix_notifications_priority", columnList = "priority")
})
@Getter
@Setter
@NoArgsConstructor
public class Notification extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Seller seller;

    @Column(name = "recipient", length = 180)
    private String recipient;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    private NotificationChannel channel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private Priority priority;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatus status;

    @Column(name = "message", length = 1000)
    private String message;

    @Column(name = "created_by", length = 120)
    private String createdBy;

    @Column(name = "sent_at")
    private Instant sentAt;
}
