package com.shopnex.service.serviceImpl;

import com.shopnex.dto.request.ProductRequest;
import com.shopnex.dto.response.ProductResponse;
import com.shopnex.exception.ResourceNotFoundException;
import com.shopnex.model.entity.Category;
import com.shopnex.model.entity.Product;
import com.shopnex.repository.CategoryRepository;
import com.shopnex.repository.ProductRepository;
import com.shopnex.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Implementation of {@link ProductService}.
 * Handles product CRUD with category association and paginated listing.
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;

    /**
     * Create a new product and link it to an existing category.
     * Validates that the referenced categoryId exists.
     */
    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = findCategoryOrThrow(request.getCategoryId());

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .imageUrl(request.getImageUrl())
                .category(category)
                .build();

        return toResponse(productRepository.save(product));
    }

    /**
     * Paginated product listing with optional filters.
     *
     * Logic:
     * - If a categoryId is provided → filter by category (with pagination)
     * - Else if a keyword is provided → full-text name search (with pagination)
     * - Otherwise → return all products (with pagination)
     *
     * Sorting is controlled by the Pageable object (e.g., sort=price,asc).
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Long categoryId, String keyword, Pageable pageable) {
        Page<Product> products;

        if (categoryId != null) {
            // Filter by category
            products = productRepository.findByCategoryId(categoryId, pageable);
        } else if (StringUtils.hasText(keyword)) {
            // Keyword search on product name
            products = productRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else {
            // No filter — return all
            products = productRepository.findAll(pageable);
        }

        return products.map(this::toResponse);
    }

    /** Retrieve a single product by ID or throw 404 */
    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return toResponse(findProductOrThrow(id));
    }

    /**
     * Update all fields of an existing product.
     * Allows re-assigning to a different category.
     */
    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProductOrThrow(id);
        Category category = findCategoryOrThrow(request.getCategoryId());

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);

        return toResponse(productRepository.save(product));
    }

    /** Delete a product by ID */
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        productRepository.delete(findProductOrThrow(id));
    }

    // ---- Private helpers ----

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
    }

    /** Map Product entity → ProductResponse DTO */
    private ProductResponse toResponse(Product product) {
        return modelMapper.map(product, ProductResponse.class);
    }
}
