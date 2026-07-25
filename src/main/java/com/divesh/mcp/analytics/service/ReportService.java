package com.divesh.mcp.analytics.service;

import com.divesh.mcp.analytics.entity.Inventory;
import com.divesh.mcp.analytics.entity.Order;
import com.divesh.mcp.analytics.entity.Seller;
import com.divesh.mcp.analytics.repository.InventoryRepository;
import com.divesh.mcp.analytics.repository.OrderRepository;
import com.divesh.mcp.analytics.repository.SellerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only, paged/filterable report pulls built on Specifications.
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final OrderRepository orderRepository;
    private final SellerRepository sellerRepository;
    private final InventoryRepository inventoryRepository;

    public ReportService(OrderRepository orderRepository,
                         SellerRepository sellerRepository,
                         InventoryRepository inventoryRepository) {
        this.orderRepository = orderRepository;
        this.sellerRepository = sellerRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public Page<Order> orderReport(Specification<Order> spec, Pageable pageable) {
        log.debug("Order report: {}", pageable);
        return orderRepository.findAll(spec, pageable);
    }

    public Page<Seller> sellerReport(Specification<Seller> spec, Pageable pageable) {
        log.debug("Seller report: {}", pageable);
        return sellerRepository.findAll(spec, pageable);
    }

    public Page<Inventory> inventoryReport(Pageable pageable) {
        log.debug("Inventory report: {}", pageable);
        return inventoryRepository.findAll(pageable);
    }
}
