package com.divesh.mcp.repository;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.model.CommissionRule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression test for P0 bug #3.
 *
 * The original finder required {@code effectiveTo IS NULL}, so a rule that is
 * currently active but carries a future end date was never matched. The
 * replacement {@link CommissionRepository#findActiveRule} must match a rule
 * whether its end date is null (open-ended) or in the future, and must NOT
 * match a rule whose window has already closed.
 */
@DataJpaTest
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CommissionRepositoryReproductionTest {

    @Autowired
    private CommissionRepository commissionRepository;

    @Test
    void currentlyActiveRuleWithFutureEndDateShouldBeFound() {
        LocalDate today = LocalDate.now();

        commissionRepository.save(new CommissionRule(
                Category.ELECTRONICS,
                SellerTier.PREMIUM,
                6.0,
                today.minusDays(1),   // effective since yesterday
                today.plusDays(30)    // ends 30 days from now -> still active today
        ));

        Optional<CommissionRule> rule = commissionRepository
                .findActiveRule(Category.ELECTRONICS, SellerTier.PREMIUM, today);

        assertTrue(rule.isPresent(),
                "a currently-active rule with a future effectiveTo must be found");
    }

    @Test
    void openEndedRuleShouldStillBeFound() {
        LocalDate today = LocalDate.now();

        commissionRepository.save(new CommissionRule(
                Category.FASHION,
                SellerTier.ELITE,
                8.0,
                today.minusDays(5),
                null                  // open-ended
        ));

        Optional<CommissionRule> rule = commissionRepository
                .findActiveRule(Category.FASHION, SellerTier.ELITE, today);

        assertTrue(rule.isPresent(),
                "an open-ended active rule must be found");
    }

    @Test
    void expiredRuleShouldNotBeFound() {
        LocalDate today = LocalDate.now();

        commissionRepository.save(new CommissionRule(
                Category.GROCERY,
                SellerTier.BEGINNER,
                3.0,
                today.minusDays(30),
                today.minusDays(1)    // window closed yesterday
        ));

        Optional<CommissionRule> rule = commissionRepository
                .findActiveRule(Category.GROCERY, SellerTier.BEGINNER, today);

        assertFalse(rule.isPresent(),
                "a rule whose window has closed must not be found");
    }
}
