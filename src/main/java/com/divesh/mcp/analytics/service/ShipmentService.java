package com.divesh.mcp.analytics.service;

import com.divesh.mcp.analytics.entity.Shipment;
import com.divesh.mcp.analytics.enums.ShipmentStatus;
import com.divesh.mcp.analytics.repository.ShipmentRepository;
import com.divesh.mcp.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ShipmentService {

    private static final Logger log = LoggerFactory.getLogger(ShipmentService.class);

    private final ShipmentRepository shipmentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public Shipment getById(UUID id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", id));
    }

    public Shipment getByTrackingNumber(String trackingNumber) {
        return shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment(awb)", trackingNumber));
    }

    public Shipment getByShipmentNumber(String shipmentNumber) {
        return shipmentRepository.findByShipmentNumber(shipmentNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment(number)", shipmentNumber));
    }

    public Page<Shipment> findAll(Pageable pageable) {
        return shipmentRepository.findAll(pageable);
    }

    public Page<Shipment> search(Specification<Shipment> spec, Pageable pageable) {
        return shipmentRepository.findAll(spec, pageable);
    }

    public List<Shipment> findByStatus(ShipmentStatus status) {
        return shipmentRepository.findByStatus(status);
    }

    @Transactional
    public Shipment save(Shipment shipment) {
        log.debug("Saving shipment {}", shipment.getTrackingNumber());
        return shipmentRepository.save(shipment);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!shipmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Shipment", id);
        }
        log.info("Deleting shipment {}", id);
        shipmentRepository.deleteById(id);
    }
}
