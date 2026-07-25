package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.dto.CategoryDto;
import com.divesh.mcp.analytics.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryDto toDto(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getParent() != null ? category.getParent().getId() : null
        );
    }

    public Category toEntity(CategoryDto dto) {
        if (dto == null) {
            return null;
        }
        Category category = new Category();
        category.setName(dto.name());
        category.setDescription(dto.description());
        return category;
    }
}
