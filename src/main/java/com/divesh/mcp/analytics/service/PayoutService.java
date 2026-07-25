package com.divesh.mcp.analytics.service;

import com.divesh.mcp.analytics.entity.Payout;
import com.divesh.mcp.analytics.enums.PayoutStatus;
import com.divesh.mcp.analytics.repository.PayoutRepository;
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
public class PayoutService {

    private static final Logger log = LoggerFactory.getLogger(PayoutService.class);

    private final PayoutRepository payoutRepository;

    public PayoutService(PayoutRepository payoutRepository) {
        this.payoutRepository = payoutRepository;
    }

    public Payout getById(UUID id) {
        return payoutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payout", id));
    }

    public Page<Payout> findAll(Pageable pageable) {
        return payoutRepository.findAll(pageable);
    }

    public Page<Payout> search(Specification<Payout> spec, Pageable pageable) {
        return payoutRepository.findAll(spec, pageable);
    }

    public List<Payout> findBySeller(UUID sellerId) {
        return payoutRepository.findBySellerId(sellerId);
    }

    public List<Payout> findByStatus(PayoutStatus status) {
        return payoutRepository.findByStatus(status);
    }

    @Transactional
    public Payout save(Payout payout) {
        log.debug("Saving payout {}", payout.getId());
        return payoutRepository.save(payout);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!payoutRepository.existsById(id)) {
            throw new ResourceNotFoundException("Payout", id);
        }
        log.info("Deleting payout {}", id);
        payoutRepository.deleteById(id);
    }
}
