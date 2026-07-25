package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.InventoryDto;
import com.divesh.mcp.analytics.dto.InventoryRequest;
import com.divesh.mcp.analytics.entity.Inventory;
import com.divesh.mcp.analytics.mapper.InventoryMapper;
import com.divesh.mcp.analytics.repository.ProductRepository;
import com.divesh.mcp.analytics.repository.WarehouseRepository;
import com.divesh.mcp.analytics.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Inventory", description = "Inventory CRUD, filtering, paging and sorting")
public class InventoryController {

    private final InventoryService inventoryService;
    private final InventoryMapper inventoryMapper;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public InventoryController(InventoryService inventoryService,
                               InventoryMapper inventoryMapper,
                               ProductRepository productRepository,
                               WarehouseRepository warehouseRepository) {
        this.inventoryService = inventoryService;
        this.inventoryMapper = inventoryMapper;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an inventory record by id")
    public InventoryDto get(@PathVariable UUID id) {
        return inventoryMapper.toDto(inventoryService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List inventory with optional filters, paging and sorting")
    public Page<InventoryDto> list(@RequestParam(required = false) UUID warehouseId,
                                   @PageableDefault(size = 20) Pageable pageable) {
        Specification<Inventory> spec = (root, query, cb) -> cb.conjunction();
        if (warehouseId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("warehouse").get("id"), warehouseId));
        }
        return inventoryService.search(spec, pageable).map(inventoryMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create an inventory record")
    public ResponseEntity<InventoryDto> create(@Valid @RequestBody InventoryRequest request) {
        Inventory saved = inventoryService.save(apply(new Inventory(), request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(inventoryMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace an inventory record")
    public InventoryDto update(@PathVariable UUID id, @Valid @RequestBody InventoryRequest request) {
        return inventoryMapper.toDto(inventoryService.save(apply(inventoryService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an inventory record")
    public void delete(@PathVariable UUID id) {
        inventoryService.deleteById(id);
    }

    private Inventory apply(Inventory inv, InventoryRequest r) {
        inv.setProduct(productRepository.getReferenceById(r.productId()));
        inv.setWarehouse(warehouseRepository.getReferenceById(r.warehouseId()));
        inv.setStock(r.stock());
        inv.setReservedStock(r.reservedStock());
        inv.setAvailableStock(r.availableStock());
        return inv;
    }
}
