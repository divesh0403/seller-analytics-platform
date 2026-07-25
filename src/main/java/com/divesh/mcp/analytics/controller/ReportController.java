package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.InventoryDto;
import com.divesh.mcp.analytics.dto.OrderDto;
import com.divesh.mcp.analytics.dto.SellerDto;
import com.divesh.mcp.analytics.entity.Order;
import com.divesh.mcp.analytics.entity.Seller;
import com.divesh.mcp.analytics.mapper.InventoryMapper;
import com.divesh.mcp.analytics.mapper.OrderMapper;
import com.divesh.mcp.analytics.mapper.SellerMapper;
import com.divesh.mcp.analytics.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Reports", description = "Read-only, paged report pulls")
public class ReportController {

    private final ReportService reportService;
    private final OrderMapper orderMapper;
    private final SellerMapper sellerMapper;
    private final InventoryMapper inventoryMapper;

    public ReportController(ReportService reportService,
                            OrderMapper orderMapper,
                            SellerMapper sellerMapper,
                            InventoryMapper inventoryMapper) {
        this.reportService = reportService;
        this.orderMapper = orderMapper;
        this.sellerMapper = sellerMapper;
        this.inventoryMapper = inventoryMapper;
    }

    @GetMapping("/orders")
    @Operation(summary = "Paged order report")
    public Page<OrderDto> orders(@PageableDefault(size = 20) Pageable pageable) {
        Specification<Order> spec = (root, query, cb) -> cb.conjunction();
        return reportService.orderReport(spec, pageable).map(orderMapper::toDto);
    }

    @GetMapping("/sellers")
    @Operation(summary = "Paged seller report")
    public Page<SellerDto> sellers(@PageableDefault(size = 20) Pageable pageable) {
        Specification<Seller> spec = (root, query, cb) -> cb.conjunction();
        return reportService.sellerReport(spec, pageable).map(sellerMapper::toDto);
    }

    @GetMapping("/inventory")
    @Operation(summary = "Paged inventory report")
    public Page<InventoryDto> inventory(@PageableDefault(size = 20) Pageable pageable) {
        return reportService.inventoryReport(pageable).map(inventoryMapper::toDto);
    }
}
