package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID>, JpaSpecificationExecutor<Inventory> {

    Optional<Inventory> findByProductId(UUID productId);

    List<Inventory> findByWarehouseId(UUID warehouseId);
}
