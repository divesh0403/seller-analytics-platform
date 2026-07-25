package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.ShipmentDto;
import com.divesh.mcp.analytics.dto.ShipmentRequest;
import com.divesh.mcp.analytics.entity.Dimensions;
import com.divesh.mcp.analytics.entity.Shipment;
import com.divesh.mcp.analytics.enums.ShipmentStatus;
import com.divesh.mcp.analytics.mapper.ShipmentMapper;
import com.divesh.mcp.analytics.repository.CourierPartnerRepository;
import com.divesh.mcp.analytics.repository.OrderRepository;
import com.divesh.mcp.analytics.repository.WarehouseRepository;
import com.divesh.mcp.analytics.service.ShipmentService;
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
@RequestMapping("/api/v1/shipments")
@Tag(name = "Shipments", description = "Shipment CRUD, filtering, paging and sorting")
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final ShipmentMapper shipmentMapper;
    private final OrderRepository orderRepository;
    private final WarehouseRepository warehouseRepository;
    private final CourierPartnerRepository courierPartnerRepository;

    public ShipmentController(ShipmentService shipmentService,
                              ShipmentMapper shipmentMapper,
                              OrderRepository orderRepository,
                              WarehouseRepository warehouseRepository,
                              CourierPartnerRepository courierPartnerRepository) {
        this.shipmentService = shipmentService;
        this.shipmentMapper = shipmentMapper;
        this.orderRepository = orderRepository;
        this.warehouseRepository = warehouseRepository;
        this.courierPartnerRepository = courierPartnerRepository;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a shipment by id")
    public ShipmentDto get(@PathVariable UUID id) {
        return shipmentMapper.toDto(shipmentService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List shipments with optional filters, paging and sorting")
    public Page<ShipmentDto> list(@RequestParam(required = false) ShipmentStatus status,
                                  @RequestParam(required = false) UUID warehouseId,
                                  @RequestParam(required = false) UUID courierId,
                                  @PageableDefault(size = 20) Pageable pageable) {
        Specification<Shipment> spec = (root, query, cb) -> cb.conjunction();
        if (status != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("status"), status));
        }
        if (warehouseId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("warehouse").get("id"), warehouseId));
        }
        if (courierId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("courier").get("id"), courierId));
        }
        return shipmentService.search(spec, pageable).map(shipmentMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create a shipment")
    public ResponseEntity<ShipmentDto> create(@Valid @RequestBody ShipmentRequest request) {
        Shipment saved = shipmentService.save(apply(new Shipment(), request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(shipmentMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a shipment")
    public ShipmentDto update(@PathVariable UUID id, @Valid @RequestBody ShipmentRequest request) {
        return shipmentMapper.toDto(shipmentService.save(apply(shipmentService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a shipment")
    public void delete(@PathVariable UUID id) {
        shipmentService.deleteById(id);
    }

    private Shipment apply(Shipment s, ShipmentRequest r) {
        s.setOrder(orderRepository.getReferenceById(r.orderId()));
        s.setWarehouse(warehouseRepository.getReferenceById(r.warehouseId()));
        s.setCourier(r.courierId() != null
                ? courierPartnerRepository.getReferenceById(r.courierId()) : null);
        s.setShipmentNumber(r.shipmentNumber());
        s.setTrackingNumber(r.trackingNumber());
        s.setCarrier(r.carrier());
        s.setStatus(r.status());
        if (r.dimensions() != null) {
            s.setDimensions(new Dimensions(
                    r.dimensions().length(), r.dimensions().width(), r.dimensions().height()));
        }
        s.setWeight(r.weight());
        s.setShippedAt(r.shippedAt());
        s.setDeliveredAt(r.deliveredAt());
        s.setEstimatedDeliveryDate(r.estimatedDeliveryDate());
        s.setDeliveryDate(r.deliveryDate());
        return s;
    }
}
