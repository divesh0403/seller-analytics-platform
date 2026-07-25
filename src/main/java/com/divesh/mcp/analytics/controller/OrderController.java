package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.OrderDto;
import com.divesh.mcp.analytics.dto.OrderRequest;
import com.divesh.mcp.analytics.entity.Order;
import com.divesh.mcp.analytics.enums.OrderStatus;
import com.divesh.mcp.analytics.mapper.OrderMapper;
import com.divesh.mcp.analytics.repository.CustomerRepository;
import com.divesh.mcp.analytics.repository.SellerRepository;
import com.divesh.mcp.analytics.service.OrderService;
import com.divesh.mcp.common.metrics.BusinessMetrics;
import com.divesh.mcp.events.DomainEventPublisher;
import com.divesh.mcp.events.OrderCreatedEvent;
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
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Order CRUD, filtering, paging and sorting")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final CustomerRepository customerRepository;
    private final SellerRepository sellerRepository;
    private final BusinessMetrics businessMetrics;
    private final DomainEventPublisher eventPublisher;

    public OrderController(OrderService orderService,
                           OrderMapper orderMapper,
                           CustomerRepository customerRepository,
                           SellerRepository sellerRepository,
                           BusinessMetrics businessMetrics,
                           DomainEventPublisher eventPublisher) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
        this.customerRepository = customerRepository;
        this.sellerRepository = sellerRepository;
        this.businessMetrics = businessMetrics;
        this.eventPublisher = eventPublisher;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an order by id")
    public OrderDto get(@PathVariable UUID id) {
        return orderMapper.toDto(orderService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List orders with optional filters, paging and sorting")
    public Page<OrderDto> list(@RequestParam(required = false) OrderStatus status,
                               @RequestParam(required = false) UUID sellerId,
                               @RequestParam(required = false) UUID customerId,
                               @PageableDefault(size = 20) Pageable pageable) {
        Specification<Order> spec = (root, query, cb) -> cb.conjunction();
        if (status != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("status"), status));
        }
        if (sellerId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("seller").get("id"), sellerId));
        }
        if (customerId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("customer").get("id"), customerId));
        }
        return orderService.search(spec, pageable).map(orderMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create an order")
    public ResponseEntity<OrderDto> create(@Valid @RequestBody OrderRequest request) {
        Order saved = orderService.save(apply(new Order(), request));
        businessMetrics.ordersCreated();
        eventPublisher.orderCreated(new OrderCreatedEvent(
                saved.getId().toString(), saved.getOrderNumber(),
                saved.getSeller() != null ? saved.getSeller().getId().toString() : null,
                saved.getTotalAmount(), java.time.Instant.now()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(orderMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace an order")
    public OrderDto update(@PathVariable UUID id, @Valid @RequestBody OrderRequest request) {
        return orderMapper.toDto(orderService.save(apply(orderService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an order")
    public void delete(@PathVariable UUID id) {
        orderService.deleteById(id);
    }

    private Order apply(Order o, OrderRequest r) {
        o.setOrderNumber(r.orderNumber());
        o.setShipmentNumber(r.shipmentNumber());
        o.setCustomer(customerRepository.getReferenceById(r.customerId()));
        o.setSeller(sellerRepository.getReferenceById(r.sellerId()));
        o.setStatus(r.status());
        o.setPaymentMode(r.paymentMode());
        o.setPaymentStatus(r.paymentStatus());
        o.setOrderValue(r.orderValue());
        o.setDiscount(r.discount());
        o.setCoupon(r.coupon());
        o.setShippingCharge(r.shippingCharge());
        o.setTax(r.tax());
        o.setCommission(r.commission());
        o.setReward(r.reward());
        o.setTotalAmount(r.totalAmount());
        o.setPlacedAt(r.placedAt());
        return o;
    }
}
