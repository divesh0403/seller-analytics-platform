package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Shipment;
import com.divesh.mcp.analytics.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    Optional<Shipment> findByOrderId(UUID orderId);

    List<Shipment> findByStatus(ShipmentStatus status);
}
