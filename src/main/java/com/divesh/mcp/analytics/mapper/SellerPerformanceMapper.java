package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.SellerPerformanceDto;
import com.divesh.mcp.analytics.entity.SellerPerformance;
import org.springframework.stereotype.Component;

@Component
public class SellerPerformanceMapper {

    public SellerPerformanceDto toDto(SellerPerformance performance) {
        if (performance == null) {
            return null;
        }
        return new SellerPerformanceDto(
                performance.getId(),
                performance.getSeller() != null ? performance.getSeller().getId() : null,
                performance.getPeriodStart(),
                performance.getPeriodEnd(),
                performance.getTotalSales(),
                performance.getTotalOrders(),
                performance.getCancelledOrders(),
                performance.getReturnRate(),
                performance.getAverageRating()
        );
    }

    public SellerPerformance toEntity(SellerPerformanceDto dto) {
        if (dto == null) {
            return null;
        }
        SellerPerformance performance = new SellerPerformance();
        performance.setPeriodStart(dto.periodStart());
        performance.setPeriodEnd(dto.periodEnd());
        performance.setTotalSales(dto.totalSales());
        performance.setTotalOrders(dto.totalOrders());
        performance.setCancelledOrders(dto.cancelledOrders());
        performance.setReturnRate(dto.returnRate());
        performance.setAverageRating(dto.averageRating());
        return performance;
    }
}
