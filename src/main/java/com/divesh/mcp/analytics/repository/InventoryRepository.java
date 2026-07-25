package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    Optional<Inventory> findByProductIdAndWarehouseId(UUID productId, UUID warehouseId);

    List<Inventory> findByWarehouseId(UUID warehouseId);

    List<Inventory> findByProductId(UUID productId);
}
