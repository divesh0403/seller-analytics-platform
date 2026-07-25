package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.OrderDto;
import com.divesh.mcp.analytics.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderDto toDto(Order o) {
        if (o == null) {
            return null;
        }
        return new OrderDto(
                o.getId(),
                o.getOrderNumber(),
                o.getShipmentNumber(),
                o.getCustomer() != null ? o.getCustomer().getId() : null,
                o.getSeller() != null ? o.getSeller().getId() : null,
                o.getStatus(),
                o.getPaymentMode(),
                o.getPaymentStatus(),
                o.getOrderValue(),
                o.getDiscount(),
                o.getCoupon(),
                o.getShippingCharge(),
                o.getTax(),
                o.getCommission(),
                o.getReward(),
                o.getTotalAmount(),
                o.getPlacedAt()
        );
    }
}
