package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.InventoryDto;
import com.divesh.mcp.analytics.entity.Inventory;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public InventoryDto toDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }
        return new InventoryDto(
                inventory.getId(),
                inventory.getProduct() != null ? inventory.getProduct().getId() : null,
                inventory.getWarehouse() != null ? inventory.getWarehouse().getId() : null,
                inventory.getStock(),
                inventory.getReservedStock(),
                inventory.getAvailableStock()
        );
    }

    public Inventory toEntity(InventoryDto dto) {
        if (dto == null) {
            return null;
        }
        Inventory inventory = new Inventory();
        inventory.setStock(dto.stock());
        inventory.setReservedStock(dto.reservedStock());
        inventory.setAvailableStock(dto.availableStock());
        return inventory;
    }
}
