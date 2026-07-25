package com.divesh.mcp.analytics.controller;

import com.divesh.mcp.analytics.dto.SellerDto;
import com.divesh.mcp.analytics.dto.SellerRequest;
import com.divesh.mcp.analytics.entity.Seller;
import com.divesh.mcp.analytics.enums.SellerStatus;
import com.divesh.mcp.analytics.mapper.SellerMapper;
import com.divesh.mcp.analytics.repository.SellerTierRepository;
import com.divesh.mcp.analytics.service.SellerService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sellers")
@Tag(name = "Sellers", description = "Seller CRUD, filtering, paging and sorting")
public class SellerController {

    private final SellerService sellerService;
    private final SellerMapper sellerMapper;
    private final SellerTierRepository sellerTierRepository;

    public SellerController(SellerService sellerService,
                            SellerMapper sellerMapper,
                            SellerTierRepository sellerTierRepository) {
        this.sellerService = sellerService;
        this.sellerMapper = sellerMapper;
        this.sellerTierRepository = sellerTierRepository;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a seller by id")
    @Cacheable(cacheNames = "sellerProfile", key = "#id")
    public SellerDto get(@PathVariable UUID id) {
        return sellerMapper.toDto(sellerService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List sellers with optional filters, paging and sorting")
    public Page<SellerDto> list(@RequestParam(required = false) SellerStatus status,
                                @RequestParam(required = false) String city,
                                @PageableDefault(size = 20) Pageable pageable) {
        Specification<Seller> spec = (root, query, cb) -> cb.conjunction();
        if (status != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("status"), status));
        }
        if (city != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("city"), city));
        }
        return sellerService.search(spec, pageable).map(sellerMapper::toDto);
    }

    @PostMapping
    @Operation(summary = "Create a seller")
    public ResponseEntity<SellerDto> create(@Valid @RequestBody SellerRequest request) {
        Seller saved = sellerService.save(apply(new Seller(), request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(sellerMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a seller")
    @CachePut(cacheNames = "sellerProfile", key = "#id")
    public SellerDto update(@PathVariable UUID id, @Valid @RequestBody SellerRequest request) {
        return sellerMapper.toDto(sellerService.save(apply(sellerService.getById(id), request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a seller")
    @CacheEvict(cacheNames = "sellerProfile", key = "#id")
    public void delete(@PathVariable UUID id) {
        sellerService.deleteById(id);
    }

    private Seller apply(Seller s, SellerRequest r) {
        s.setSellerCode(r.sellerCode());
        s.setSellerName(r.sellerName());
        s.setLegalName(r.legalName());
        s.setEmail(r.email());
        s.setMobile(r.mobile());
        s.setGstNumber(r.gstNumber());
        s.setPanNumber(r.panNumber());
        s.setBusinessType(r.businessType());
        s.setOnboardingDate(r.onboardingDate());
        s.setStatus(r.status());
        s.setTier(sellerTierRepository.getReferenceById(r.tierId()));
        s.setRating(r.rating());
        s.setCity(r.city());
        s.setState(r.state());
        s.setCountry(r.country());
        s.setWarehousePreference(r.warehousePreference());
        s.setKycVerified(r.kycVerified());
        s.setBankVerified(r.bankVerified());
        return s;
    }
}
