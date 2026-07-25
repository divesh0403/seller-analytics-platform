package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.SellerAddressDto;
import com.divesh.mcp.analytics.entity.SellerAddress;
import org.springframework.stereotype.Component;

@Component
public class SellerAddressMapper {

    public SellerAddressDto toDto(SellerAddress address) {
        if (address == null) {
            return null;
        }
        return new SellerAddressDto(
                address.getId(),
                address.getSeller() != null ? address.getSeller().getId() : null,
                address.getType(),
                address.getLine1(),
                address.getLine2(),
                address.getCity(),
                address.getState(),
                address.getCountry(),
                address.getPostalCode()
        );
    }

    public SellerAddress toEntity(SellerAddressDto dto) {
        if (dto == null) {
            return null;
        }
        SellerAddress address = new SellerAddress();
        address.setType(dto.type());
        address.setLine1(dto.line1());
        address.setLine2(dto.line2());
        address.setCity(dto.city());
        address.setState(dto.state());
        address.setCountry(dto.country());
        address.setPostalCode(dto.postalCode());
        return address;
    }
}
