package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.BusinessType;
import com.divesh.mcp.analytics.enums.SellerStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SellerDto(
        UUID id,
        String sellerCode,
        String sellerName,
        String legalName,
        String email,
        String mobile,
        String gstNumber,
        String panNumber,
        BusinessType businessType,
        LocalDate onboardingDate,
        SellerStatus status,
        UUID tierId,
        BigDecimal rating,
        String city,
        String state,
        String country,
        String warehousePreference,
        boolean kycVerified,
        boolean bankVerified
) implements java.io.Serializable {
}
