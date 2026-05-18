package com.shopnex.service.serviceImpl;

import com.shopnex.dto.request.CategoryRequest;
import com.shopnex.dto.response.CategoryResponse;
import com.shopnex.exception.BadRequestException;
import com.shopnex.exception.ResourceNotFoundException;
import com.shopnex.model.entity.Category;
import com.shopnex.repository.CategoryRepository;
import com.shopnex.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link CategoryService}.
 * Handles CRUD operations for product categories.
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;

    /**
     * Create a new product category.
     * Validates uniqueness of category name (case-insensitive).
     */
    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        // Prevent duplicate category names
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BadRequestException(
                    "Category with name '" + request.getName() + "' already exists.");
        }
        Category category = modelMapper.map(request, Category.class);
        return modelMapper.map(categoryRepository.save(category), CategoryResponse.class);
    }

    /** Retrieve all categories (no pagination — typically a short list) */
    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(cat -> modelMapper.map(cat, CategoryResponse.class))
                .collect(Collectors.toList());
    }

    /** Retrieve a single category by its ID */
    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = findOrThrow(id);
        return modelMapper.map(category, CategoryResponse.class);
    }

    /**
     * Update an existing category's name and/or description.
     * Validates that the new name doesn't conflict with another category.
     */
    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = findOrThrow(id);

        // Allow same name (no change), but reject if another category uses it
        boolean nameConflict = categoryRepository.findByNameIgnoreCase(request.getName())
                .map(found -> !found.getId().equals(id))
                .orElse(false);
        if (nameConflict) {
            throw new BadRequestException(
                    "Another category with name '" + request.getName() + "' already exists.");
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        return modelMapper.map(categoryRepository.save(category), CategoryResponse.class);
    }

    /** Delete a category by ID */
    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = findOrThrow(id);
        categoryRepository.delete(category);
    }

    /** Shared helper — throw 404 if category not found */
    private Category findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }
}
