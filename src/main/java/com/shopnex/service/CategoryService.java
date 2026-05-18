package com.shopnex.service;

import com.shopnex.dto.request.CategoryRequest;
import com.shopnex.dto.response.CategoryResponse;

import java.util.List;

/**
 * Service contract for product category CRUD operations.
 */
public interface CategoryService {

    CategoryResponse createCategory(CategoryRequest request);

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long id);

    CategoryResponse updateCategory(Long id, CategoryRequest request);

    void deleteCategory(Long id);
}
