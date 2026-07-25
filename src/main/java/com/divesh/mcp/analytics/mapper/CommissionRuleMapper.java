package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.CommissionRuleDto;
import com.divesh.mcp.analytics.entity.CommissionRule;
import org.springframework.stereotype.Component;

@Component
public class CommissionRuleMapper {

    public CommissionRuleDto toDto(CommissionRule c) {
        if (c == null) {
            return null;
        }
        return new CommissionRuleDto(
                c.getId(),
                c.getCategory() != null ? c.getCategory().getId() : null,
                c.getTier() != null ? c.getTier().getId() : null,
                c.getCommissionRate(),
                c.getEffectiveFrom(),
                c.getEffectiveTo(),
                c.isActive()
        );
    }
}
