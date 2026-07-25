package com.divesh.mcp.repository;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.model.CommissionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface CommissionRepository extends JpaRepository<CommissionRule, Long> {

    /**
     * Finds the rule in effect for the given category/tier on the given date.
     * A rule is active when it started on or before the date and either has no
     * end date (open-ended) or ends on or after the date.
     */
    @Query("""
            SELECT c FROM CommissionRule c
            WHERE c.category = :category
              AND c.sellerTier = :sellerTier
              AND c.effectiveFrom <= :date
              AND (c.effectiveTo IS NULL OR c.effectiveTo >= :date)
            """)
    Optional<CommissionRule> findActiveRule(
            @Param("category") Category category,
            @Param("sellerTier") SellerTier sellerTier,
            @Param("date") LocalDate date
    );

}