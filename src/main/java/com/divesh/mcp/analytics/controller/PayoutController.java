package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.PayoutDto;
import com.divesh.mcp.analytics.dto.PayoutRequest;
import com.divesh.mcp.analytics.entity.Payout;
import com.divesh.mcp.analytics.enums.PayoutStatus;
import com.divesh.mcp.analytics.mapper.PayoutMapper;
import com.divesh.mcp.analytics.repository.SellerRepository;
import com.divesh.mcp.analytics.service.PayoutService;
import com.divesh.mcp.common.metrics.BusinessMetrics;
import com.divesh.mcp.events.DomainEventPublisher;
import com.divesh.mcp.events.PayoutGeneratedEvent;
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
@RequestMapping("/api/v1/payouts")
@Tag(name = "Payouts", description = "Payout CRUD, filtering, paging and sorting")
public class PayoutController {

    private final PayoutService payoutService;
    private final PayoutMapper payoutMapper;
    private final SellerRepository sellerRepository;
    private final BusinessMetrics businessMetrics;
    private final DomainEventPublisher eventPublisher;

    public PayoutController(PayoutService payoutService,
                            PayoutMapper payoutMapper,
                            SellerRepository sellerRepository,
                            BusinessMetrics businessMetrics,
                            DomainEventPublisher eventPublisher) {
        this.payoutService = payoutService;
        this.payoutMapper = payoutMapper;
        this.sellerRepository = sellerRepository;
        this.businessMetrics = businessMetrics;
        this.eventPublisher = eventPublisher;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a payout by id")
    public PayoutDto get(@PathVariable UUID id) {
        return payoutMapper.toDto(payoutService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List payouts with optional filters, paging and sorting")
    public Page<PayoutDto> list(@RequestParam(required = false) UUID sellerId,
                                @RequestParam(required = false) PayoutStatus status,
                                @PageableDefault(size = 20) Pageable pageable) {
        Specification<Payout> spec = (root, query, cb) -> cb.conjunction();
        if (sellerId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("seller").get("id"), sellerId));
        }
        if (status != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("status"), status));
        }
        return payoutService.search(spec, pageable).map(payoutMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create a payout")
    public ResponseEntity<PayoutDto> create(@Valid @RequestBody PayoutRequest request) {
        Payout saved = payoutService.save(apply(new Payout(), request));
        businessMetrics.payoutGenerated();
        eventPublisher.payoutGenerated(new PayoutGeneratedEvent(
                saved.getId().toString(),
                saved.getSeller() != null ? saved.getSeller().getId().toString() : null,
                saved.getAmount(), java.time.Instant.now()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(payoutMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a payout")
    public PayoutDto update(@PathVariable UUID id, @Valid @RequestBody PayoutRequest request) {
        return payoutMapper.toDto(payoutService.save(apply(payoutService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a payout")
    public void delete(@PathVariable UUID id) {
        payoutService.deleteById(id);
    }

    private Payout apply(Payout p, PayoutRequest r) {
        p.setSeller(sellerRepository.getReferenceById(r.sellerId()));
        p.setAmount(r.amount());
        p.setStatus(r.status());
        p.setPeriodStart(r.periodStart());
        p.setPeriodEnd(r.periodEnd());
        p.setProcessedAt(r.processedAt());
        return p;
    }
}
