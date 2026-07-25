package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.SellerDto;
import com.divesh.mcp.analytics.entity.Seller;
import org.springframework.stereotype.Component;

/**
 * Maps between {@link Seller} and {@link SellerDto}. Only scalar fields and the
 * tier identifier are mapped; associations (addresses, performance, tier entity)
 * are left for the caller so the mapper never triggers lazy loading.
 */
@Component
public class SellerMapper {

    public SellerDto toDto(Seller seller) {
        if (seller == null) {
            return null;
        }
        return new SellerDto(
                seller.getId(),
                seller.getSellerCode(),
                seller.getSellerName(),
                seller.getLegalName(),
                seller.getEmail(),
                seller.getMobile(),
                seller.getGstNumber(),
                seller.getPanNumber(),
                seller.getBusinessType(),
                seller.getOnboardingDate(),
                seller.getStatus(),
                seller.getTier() != null ? seller.getTier().getId() : null,
                seller.getRating(),
                seller.getCity(),
                seller.getState(),
                seller.getCountry(),
                seller.getWarehousePreference(),
                seller.isKycVerified(),
                seller.isBankVerified()
        );
    }

    public Seller toEntity(SellerDto dto) {
        if (dto == null) {
            return null;
        }
        Seller seller = new Seller();
        seller.setSellerCode(dto.sellerCode());
        seller.setSellerName(dto.sellerName());
        seller.setLegalName(dto.legalName());
        seller.setEmail(dto.email());
        seller.setMobile(dto.mobile());
        seller.setGstNumber(dto.gstNumber());
        seller.setPanNumber(dto.panNumber());
        seller.setBusinessType(dto.businessType());
        seller.setOnboardingDate(dto.onboardingDate());
        seller.setStatus(dto.status());
        seller.setRating(dto.rating());
        seller.setCity(dto.city());
        seller.setState(dto.state());
        seller.setCountry(dto.country());
        seller.setWarehousePreference(dto.warehousePreference());
        seller.setKycVerified(dto.kycVerified());
        seller.setBankVerified(dto.bankVerified());
        return seller;
    }
}
