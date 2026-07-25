package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.CommissionRuleDto;
import com.divesh.mcp.analytics.dto.CommissionRuleRequest;
import com.divesh.mcp.analytics.entity.CommissionRule;
import com.divesh.mcp.analytics.mapper.CommissionRuleMapper;
import com.divesh.mcp.analytics.repository.CategoryRepository;
import com.divesh.mcp.analytics.repository.SellerTierRepository;
import com.divesh.mcp.analytics.service.CommissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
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
@RequestMapping("/api/v1/commission-rules")
@Tag(name = "Commission Rules", description = "Commission rule CRUD, filtering, paging and sorting")
public class CommissionRuleController {

    private final CommissionService commissionService;
    private final CommissionRuleMapper commissionRuleMapper;
    private final CategoryRepository categoryRepository;
    private final SellerTierRepository sellerTierRepository;

    public CommissionRuleController(CommissionService commissionService,
                                    CommissionRuleMapper commissionRuleMapper,
                                    CategoryRepository categoryRepository,
                                    SellerTierRepository sellerTierRepository) {
        this.commissionService = commissionService;
        this.commissionRuleMapper = commissionRuleMapper;
        this.categoryRepository = categoryRepository;
        this.sellerTierRepository = sellerTierRepository;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a commission rule by id")
    @Cacheable(cacheNames = "commissionRules", key = "#id")
    public CommissionRuleDto get(@PathVariable UUID id) {
        return commissionRuleMapper.toDto(commissionService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List commission rules with optional filters, paging and sorting")
    public Page<CommissionRuleDto> list(@RequestParam(required = false) UUID tierId,
                                        @RequestParam(required = false) UUID categoryId,
                                        @RequestParam(required = false) Boolean active,
                                        @PageableDefault(size = 20) Pageable pageable) {
        Specification<CommissionRule> spec = (root, query, cb) -> cb.conjunction();
        if (tierId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("tier").get("id"), tierId));
        }
        if (categoryId != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("category").get("id"), categoryId));
        }
        if (active != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("active"), active));
        }
        return commissionService.search(spec, pageable).map(commissionRuleMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create a commission rule")
    public ResponseEntity<CommissionRuleDto> create(@Valid @RequestBody CommissionRuleRequest request) {
        CommissionRule saved = commissionService.save(apply(new CommissionRule(), request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(commissionRuleMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a commission rule")
    @CachePut(cacheNames = "commissionRules", key = "#id")
    public CommissionRuleDto update(@PathVariable UUID id,
                                    @Valid @RequestBody CommissionRuleRequest request) {
        return commissionRuleMapper.toDto(commissionService.save(apply(commissionService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a commission rule")
    @CacheEvict(cacheNames = "commissionRules", key = "#id")
    public void delete(@PathVariable UUID id) {
        commissionService.deleteById(id);
    }

    private CommissionRule apply(CommissionRule c, CommissionRuleRequest r) {
        c.setCategory(r.categoryId() != null
                ? categoryRepository.getReferenceById(r.categoryId()) : null);
        c.setTier(sellerTierRepository.getReferenceById(r.tierId()));
        c.setCommissionRate(r.commissionRate());
        c.setEffectiveFrom(r.effectiveFrom());
        c.setEffectiveTo(r.effectiveTo());
        c.setActive(r.active());
        return c;
    }
}
