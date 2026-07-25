package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.DimensionsDto;
import com.divesh.mcp.analytics.dto.ProductDto;
import com.divesh.mcp.analytics.entity.Dimensions;
import com.divesh.mcp.analytics.entity.Product;
import org.springframework.stereotype.Component;

/**
 * Maps between {@link Product} and {@link ProductDto}. Associations are mapped
 * as identifiers only, so the mapper never triggers lazy loading.
 */
@Component
public class ProductMapper {

    public ProductDto toDto(Product product) {
        if (product == null) {
            return null;
        }
        Dimensions d = product.getDimensions();
        DimensionsDto dimensions = d == null ? null
                : new DimensionsDto(d.getLength(), d.getWidth(), d.getHeight());
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getUpc(),
                product.getEan(),
                product.getDescription(),
                dimensions,
                product.getWeight(),
                product.getHsn(),
                product.getGst(),
                product.getMrp(),
                product.getSellingPrice(),
                product.getStatus(),
                product.getSeller() != null ? product.getSeller().getId() : null,
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getSubCategory() != null ? product.getSubCategory().getId() : null,
                product.getBrand() != null ? product.getBrand().getId() : null
        );
    }

    public Product toEntity(ProductDto dto) {
        if (dto == null) {
            return null;
        }
        Product product = new Product();
        product.setName(dto.name());
        product.setSku(dto.sku());
        product.setUpc(dto.upc());
        product.setEan(dto.ean());
        product.setDescription(dto.description());
        if (dto.dimensions() != null) {
            product.setDimensions(new Dimensions(
                    dto.dimensions().length(),
                    dto.dimensions().width(),
                    dto.dimensions().height()));
        }
        product.setWeight(dto.weight());
        product.setHsn(dto.hsn());
        product.setGst(dto.gst());
        product.setMrp(dto.mrp());
        product.setSellingPrice(dto.sellingPrice());
        product.setStatus(dto.status());
        return product;
    }
}
