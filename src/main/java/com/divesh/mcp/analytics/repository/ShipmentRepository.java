package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Shipment;
import com.divesh.mcp.analytics.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID>, JpaSpecificationExecutor<Shipment> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    Optional<Shipment> findByShipmentNumber(String shipmentNumber);

    Optional<Shipment> findByOrderId(UUID orderId);

    List<Shipment> findByCourierId(UUID courierId);

    List<Shipment> findByStatus(ShipmentStatus status);
}
