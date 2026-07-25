package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.PayoutDto;
import com.divesh.mcp.analytics.entity.Payout;
import org.springframework.stereotype.Component;

@Component
public class PayoutMapper {

    public PayoutDto toDto(Payout p) {
        if (p == null) {
            return null;
        }
        return new PayoutDto(
                p.getId(),
                p.getSeller() != null ? p.getSeller().getId() : null,
                p.getAmount(),
                p.getStatus(),
                p.getPeriodStart(),
                p.getPeriodEnd(),
                p.getProcessedAt()
        );
    }
}
