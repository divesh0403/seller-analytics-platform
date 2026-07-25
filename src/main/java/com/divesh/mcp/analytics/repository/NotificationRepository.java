package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Notification;
import com.divesh.mcp.analytics.enums.NotificationChannel;
import com.divesh.mcp.analytics.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findBySellerId(UUID sellerId);

    List<Notification> findByStatus(NotificationStatus status);

    List<Notification> findByChannel(NotificationChannel channel);
}
