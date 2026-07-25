package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.CommissionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface CommissionRuleRepository extends JpaRepository<CommissionRule, UUID>, JpaSpecificationExecutor<CommissionRule> {

    List<CommissionRule> findByCategoryIdAndTierId(UUID categoryId, UUID tierId);

    List<CommissionRule> findByActiveTrue();
}
