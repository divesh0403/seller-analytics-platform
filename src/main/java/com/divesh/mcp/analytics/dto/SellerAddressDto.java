package com.divesh.mcp.analytics.dto;

import com.divesh.mcp.analytics.enums.AddressType;

import java.util.UUID;

public record SellerAddressDto(
        UUID id,
        UUID sellerId,
        AddressType type,
        String line1,
        String line2,
        String city,
        String state,
        String country,
        String postalCode
) {
}
