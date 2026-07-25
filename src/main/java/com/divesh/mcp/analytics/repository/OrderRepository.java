package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Order;
import com.divesh.mcp.analytics.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Optional<Order> findByShipmentNumber(String shipmentNumber);

    List<Order> findByCustomerId(UUID customerId);

    @QueryHints(@QueryHint(name = org.hibernate.jpa.AvailableHints.HINT_READ_ONLY, value = "true"))
    List<Order> findByStatus(OrderStatus status);

    Page<Order> findBySellerId(UUID sellerId, Pageable pageable);
}
