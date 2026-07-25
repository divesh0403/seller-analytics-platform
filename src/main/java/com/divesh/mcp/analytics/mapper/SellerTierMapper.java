package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.SellerTierDto;
import com.divesh.mcp.analytics.entity.SellerTier;
import org.springframework.stereotype.Component;

@Component
public class SellerTierMapper {

    public SellerTierDto toDto(SellerTier tier) {
        if (tier == null) {
            return null;
        }
        return new SellerTierDto(
                tier.getId(),
                tier.getName(),
                tier.getDescription(),
                tier.getMinMonthlySales(),
                tier.getCommissionDiscountRate()
        );
    }

    public SellerTier toEntity(SellerTierDto dto) {
        if (dto == null) {
            return null;
        }
        SellerTier tier = new SellerTier();
        tier.setName(dto.name());
        tier.setDescription(dto.description());
        tier.setMinMonthlySales(dto.minMonthlySales());
        tier.setCommissionDiscountRate(dto.commissionDiscountRate());
        return tier;
    }
}
