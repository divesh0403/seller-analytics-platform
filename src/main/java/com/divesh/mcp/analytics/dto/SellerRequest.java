package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.BusinessType;
import com.divesh.mcp.analytics.enums.SellerStatus;
import com.divesh.mcp.common.validation.Gstin;
import com.divesh.mcp.common.validation.Pan;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SellerRequest(
        @NotBlank String sellerCode,
        @NotBlank String sellerName,
        @NotBlank String legalName,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "[6-9][0-9]{9}") String mobile,
        @NotBlank @Gstin String gstNumber,
        @NotBlank @Pan String panNumber,
        @NotNull BusinessType businessType,
        @NotNull @PastOrPresent LocalDate onboardingDate,
        @NotNull SellerStatus status,
        @NotNull UUID tierId,
        @DecimalMin("0.0") @DecimalMax("5.0") BigDecimal rating,
        String city,
        String state,
        String country,
        String warehousePreference,
        boolean kycVerified,
        boolean bankVerified
) {
}
