package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.CustomerStatus;
import com.divesh.mcp.analytics.enums.MembershipTier;

import java.math.BigDecimal;
import java.util.UUID;

public record CustomerDto(
        UUID id,
        String name,
        String email,
        String phone,
        MembershipTier membership,
        String preferredLanguage,
        BigDecimal walletBalance,
        String city,
        String state,
        String country,
        CustomerStatus status
) {
}
