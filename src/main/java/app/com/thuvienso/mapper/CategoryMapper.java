package app.com.thuvienso.mapper;

import app.com.thuvienso.dto.request.CategoryRequest;
import app.com.thuvienso.dto.response.CategoryResponse;
import app.com.thuvienso.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }

        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        return response;
    }

    public Category toEntity(CategoryRequest request) {
        if (request == null) {
            return null;
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());

        return category;
    }

    public void updateEntity(CategoryRequest request, Category category) {
        if (request == null || category == null) {
            return;
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());
    }
}
