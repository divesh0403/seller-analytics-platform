package com.divesh.mcp.service;

import com.divesh.mcp.dto.CommissionResponse;
import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.common.metrics.BusinessMetrics;
import com.divesh.mcp.exception.CommissionRuleNotFoundException;
import com.divesh.mcp.exception.InvalidCommissionInputException;
import com.divesh.mcp.model.CommissionRule;
import com.divesh.mcp.repository.CommissionRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

@Service
public class CommissionService {
    private static final Logger log =
            LoggerFactory.getLogger(CommissionService.class);

    private final CommissionRepository commissionRepository;
    private final BusinessMetrics businessMetrics;

    public CommissionService(CommissionRepository commissionRepository,
                             BusinessMetrics businessMetrics) {
        this.commissionRepository = commissionRepository;
        this.businessMetrics = businessMetrics;
    }

    public CommissionResponse calculateCommission(double orderValue,
                                                  Category category,
                                                  SellerTier sellerTier) {

        if (orderValue <= 0) {
            throw new InvalidCommissionInputException(
                    "Order value must be greater than zero, but was " + orderValue);
        }

        CommissionRule rule = commissionRepository
                .findActiveRule(category, sellerTier, LocalDate.now())
                .orElseThrow(() ->
                        new CommissionRuleNotFoundException(category, sellerTier));

        double rate = rule.getCommissionRate();

        double commission = orderValue * rate / 100;
        double gst = commission * 0.18;
        double totalFee = commission + gst;
        log.info("Calculating commission for orderValue={}, category={}, sellerTier={}",
                orderValue,
                category,
                sellerTier);
        log.info("Commission rule selected: rate={}%",
                rule.getCommissionRate());
        log.info("Commission calculated successfully. Total Fee={}", totalFee);
        businessMetrics.commissionCalculated();

        return new CommissionResponse(
                orderValue,
                category,
                sellerTier,
                rate,
                commission,
                gst,
                totalFee
        );

    }
}