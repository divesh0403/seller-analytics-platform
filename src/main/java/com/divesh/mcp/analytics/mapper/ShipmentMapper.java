package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.DimensionsDto;
import com.divesh.mcp.analytics.dto.ShipmentDto;
import com.divesh.mcp.analytics.entity.Dimensions;
import com.divesh.mcp.analytics.entity.Shipment;
import org.springframework.stereotype.Component;

@Component
public class ShipmentMapper {

    public ShipmentDto toDto(Shipment s) {
        if (s == null) {
            return null;
        }
        Dimensions d = s.getDimensions();
        DimensionsDto dimensions = d == null ? null
                : new DimensionsDto(d.getLength(), d.getWidth(), d.getHeight());
        return new ShipmentDto(
                s.getId(),
                s.getOrder() != null ? s.getOrder().getId() : null,
                s.getWarehouse() != null ? s.getWarehouse().getId() : null,
                s.getCourier() != null ? s.getCourier().getId() : null,
                s.getShipmentNumber(),
                s.getTrackingNumber(),
                s.getCarrier(),
                s.getStatus(),
                dimensions,
                s.getWeight(),
                s.getShippedAt(),
                s.getDeliveredAt(),
                s.getEstimatedDeliveryDate(),
                s.getDeliveryDate()
        );
    }
}
