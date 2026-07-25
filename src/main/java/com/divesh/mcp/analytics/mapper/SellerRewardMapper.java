package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.SellerRewardDto;
import com.divesh.mcp.analytics.entity.SellerReward;
import org.springframework.stereotype.Component;

@Component
public class SellerRewardMapper {

    public SellerRewardDto toDto(SellerReward r) {
        if (r == null) {
            return null;
        }
        return new SellerRewardDto(
                r.getId(),
                r.getSeller() != null ? r.getSeller().getId() : null,
                r.getType(),
                r.getAmount(),
                r.getRewardPercentage(),
                r.getCampaign(),
                r.getEffectiveFrom(),
                r.getEffectiveTo(),
                r.getDescription(),
                r.getAwardedAt()
        );
    }
}
