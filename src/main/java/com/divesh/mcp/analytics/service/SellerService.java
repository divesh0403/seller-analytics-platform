package com.divesh.mcp.analytics.service;

import com.divesh.mcp.analytics.entity.Seller;
import com.divesh.mcp.analytics.enums.SellerStatus;
import com.divesh.mcp.analytics.repository.SellerRepository;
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

/**
 * Read/write access to {@link Seller}. Named explicitly to coexist with the
 * legacy {@code com.divesh.mcp.service.SellerService} used by the MCP tools.
 */
@Service("analyticsSellerService")
@Transactional(readOnly = true)
public class SellerService {

    private static final Logger log = LoggerFactory.getLogger(SellerService.class);

    private final SellerRepository sellerRepository;

    public SellerService(SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    public Seller getById(UUID id) {
        return sellerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller", id));
    }

    public Seller getByEmail(String email) {
        return sellerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Seller(email)", email));
    }

    public Seller getBySellerCode(String sellerCode) {
        return sellerRepository.findBySellerCode(sellerCode)
                .orElseThrow(() -> new ResourceNotFoundException("Seller(code)", sellerCode));
    }

    public Page<Seller> findAll(Pageable pageable) {
        return sellerRepository.findAll(pageable);
    }

    public Page<Seller> search(Specification<Seller> spec, Pageable pageable) {
        return sellerRepository.findAll(spec, pageable);
    }

    public List<Seller> findByStatus(SellerStatus status) {
        return sellerRepository.findByStatus(status);
    }

    @Transactional
    public Seller save(Seller seller) {
        log.debug("Saving seller {}", seller.getSellerCode());
        return sellerRepository.save(seller);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!sellerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Seller", id);
        }
        log.info("Deleting seller {}", id);
        sellerRepository.deleteById(id);
    }
}
