package com.divesh.mcp.analytics.service;

import com.divesh.mcp.analytics.entity.CommissionRule;
import com.divesh.mcp.analytics.repository.CommissionRuleRepository;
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
 * Read/write access to the analytics {@link CommissionRule}. Named explicitly
 * to coexist with the legacy {@code com.divesh.mcp.service.CommissionService}
 * that backs the MCP {@code calculateCommission} tool.
 */
@Service("analyticsCommissionService")
@Transactional(readOnly = true)
public class CommissionService {

    private static final Logger log = LoggerFactory.getLogger(CommissionService.class);

    private final CommissionRuleRepository commissionRuleRepository;

    public CommissionService(CommissionRuleRepository commissionRuleRepository) {
        this.commissionRuleRepository = commissionRuleRepository;
    }

    public CommissionRule getById(UUID id) {
        return commissionRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommissionRule", id));
    }

    public Page<CommissionRule> findAll(Pageable pageable) {
        return commissionRuleRepository.findAll(pageable);
    }

    public Page<CommissionRule> search(Specification<CommissionRule> spec, Pageable pageable) {
        return commissionRuleRepository.findAll(spec, pageable);
    }

    public List<CommissionRule> findActive() {
        return commissionRuleRepository.findByActiveTrue();
    }

    public List<CommissionRule> findByCategoryAndTier(UUID categoryId, UUID tierId) {
        return commissionRuleRepository.findByCategoryIdAndTierId(categoryId, tierId);
    }

    @Transactional
    public CommissionRule save(CommissionRule rule) {
        log.debug("Saving commission rule {}", rule.getId());
        return commissionRuleRepository.save(rule);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!commissionRuleRepository.existsById(id)) {
            throw new ResourceNotFoundException("CommissionRule", id);
        }
        log.info("Deleting commission rule {}", id);
        commissionRuleRepository.deleteById(id);
    }
}
