package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.SellerRewardDto;
import com.divesh.mcp.analytics.dto.RewardRequest;
import com.divesh.mcp.analytics.entity.SellerReward;
import com.divesh.mcp.analytics.enums.RewardType;
import com.divesh.mcp.analytics.mapper.SellerRewardMapper;
import com.divesh.mcp.analytics.repository.SellerRepository;
import com.divesh.mcp.analytics.service.RewardService;
import com.divesh.mcp.common.metrics.BusinessMetrics;
import com.divesh.mcp.events.DomainEventPublisher;
import com.divesh.mcp.events.RewardCalculatedEvent;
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
@RequestMapping("/api/v1/rewards")
@Tag(name = "Rewards", description = "Seller reward CRUD, filtering, paging and sorting")
public class RewardController {

    private final RewardService rewardService;
    private final SellerRewardMapper sellerRewardMapper;
    private final SellerRepository sellerRepository;
    private final BusinessMetrics businessMetrics;
    private final DomainEventPublisher eventPublisher;

    public RewardController(RewardService rewardService,
                            SellerRewardMapper sellerRewardMapper,
                            SellerRepository sellerRepository,
                            BusinessMetrics businessMetrics,
                            DomainEventPublisher eventPublisher) {
        this.rewardService = rewardService;
        this.sellerRewardMapper = sellerRewardMapper;
        this.sellerRepository = sellerRepository;
        this.businessMetrics = businessMetrics;
        this.eventPublisher = eventPublisher;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a reward by id")
    public SellerRewardDto get(@PathVariable UUID id) {
        return sellerRewardMapper.toDto(rewardService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List rewards with optional filters, paging and sorting")
    public Page<SellerRewardDto> list(@RequestParam(required = false) UUID sellerId,
                                      @RequestParam(required = false) RewardType type,
                                      @RequestParam(required = false) String campaign,
                                      @PageableDefault(size = 20) Pageable pageable) {
        Specification<SellerReward> spec = (root, query, cb) -> cb.conjunction();
        if (sellerId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("seller").get("id"), sellerId));
        }
        if (type != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("type"), type));
        }
        if (campaign != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("campaign"), campaign));
        }
        return rewardService.search(spec, pageable).map(sellerRewardMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create a reward")
    public ResponseEntity<SellerRewardDto> create(@Valid @RequestBody RewardRequest request) {
        SellerReward saved = rewardService.save(apply(new SellerReward(), request));
        businessMetrics.rewardProcessed();
        eventPublisher.rewardCalculated(new RewardCalculatedEvent(
                saved.getId().toString(),
                saved.getSeller() != null ? saved.getSeller().getId().toString() : null,
                saved.getAmount(), java.time.Instant.now()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(sellerRewardMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a reward")
    public SellerRewardDto update(@PathVariable UUID id, @Valid @RequestBody RewardRequest request) {
        return sellerRewardMapper.toDto(rewardService.save(apply(rewardService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a reward")
    public void delete(@PathVariable UUID id) {
        rewardService.deleteById(id);
    }

    private SellerReward apply(SellerReward sr, RewardRequest r) {
        sr.setSeller(sellerRepository.getReferenceById(r.sellerId()));
        sr.setType(r.type());
        sr.setAmount(r.amount());
        sr.setRewardPercentage(r.rewardPercentage());
        sr.setCampaign(r.campaign());
        sr.setEffectiveFrom(r.effectiveFrom());
        sr.setEffectiveTo(r.effectiveTo());
        sr.setDescription(r.description());
        sr.setAwardedAt(r.awardedAt());
        return sr;
    }
}
