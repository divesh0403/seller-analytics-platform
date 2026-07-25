package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.BrandDto;
import com.divesh.mcp.analytics.entity.Brand;
import org.springframework.stereotype.Component;

@Component
public class BrandMapper {

    public BrandDto toDto(Brand brand) {
        if (brand == null) {
            return null;
        }
        return new BrandDto(
                brand.getId(),
                brand.getCode(),
                brand.getName(),
                brand.getDescription(),
                brand.getCountry()
        );
    }

    public Brand toEntity(BrandDto dto) {
        if (dto == null) {
            return null;
        }
        Brand brand = new Brand();
        brand.setCode(dto.code());
        brand.setName(dto.name());
        brand.setDescription(dto.description());
        brand.setCountry(dto.country());
        return brand;
    }
}
