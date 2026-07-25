package com.divesh.mcp.service;

import com.divesh.mcp.dto.CommissionResponse;
import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.exception.CommissionRuleNotFoundException;
import com.divesh.mcp.exception.InvalidCommissionInputException;
import com.divesh.mcp.model.CommissionRule;
import com.divesh.mcp.repository.CommissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @Mock
    private CommissionRepository commissionRepository;

    @Mock
    private com.divesh.mcp.common.metrics.BusinessMetrics businessMetrics;

    @InjectMocks
    private CommissionService commissionService;

    @Test
    void calculatesCommissionGstAndTotalAndEchoesInputs() {
        when(commissionRepository.findActiveRule(
                eq(Category.ELECTRONICS), eq(SellerTier.PREMIUM), any(LocalDate.class)))
                .thenReturn(Optional.of(new CommissionRule(
                        Category.ELECTRONICS, SellerTier.PREMIUM, 6.0,
                        LocalDate.now().minusDays(1), null)));

        CommissionResponse response = commissionService.calculateCommission(
                1000.0, Category.ELECTRONICS, SellerTier.PREMIUM);

        // 6% of 1000 = 60; GST 18% of 60 = 10.8; total = 70.8
        assertEquals(6.0, response.getCommissionRate());
        assertEquals(60.0, response.getCommission());
        assertEquals(10.8, response.getGst(), 1e-9);
        assertEquals(70.8, response.getTotalFee(), 1e-9);
        // guards P0 bug #1: inputs must be echoed back
        assertEquals(Category.ELECTRONICS, response.getCategory());
        assertEquals(SellerTier.PREMIUM, response.getSellerTier());
    }

    @Test
    void throwsWhenNoActiveRuleExists() {
        when(commissionRepository.findActiveRule(any(), any(), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        assertThrows(CommissionRuleNotFoundException.class, () ->
                commissionService.calculateCommission(500.0, Category.GROCERY, SellerTier.ELITE));
    }

    @Test
    void throwsInvalidInputForNonPositiveOrderValueWithoutHittingRepository() {
        // Guards the MCP path, which bypasses the controller's @Valid checks.
        assertThrows(InvalidCommissionInputException.class, () ->
                commissionService.calculateCommission(0.0, Category.ELECTRONICS, SellerTier.PREMIUM));

        verifyNoInteractions(commissionRepository);
    }
}
