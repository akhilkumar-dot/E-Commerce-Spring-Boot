package com.shopnex.service;

import com.shopnex.dto.request.ProductRequest;
import com.shopnex.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service contract for product CRUD and listing operations.
 */
public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    /** Paginated product listing with optional category filter and keyword search */
    Page<ProductResponse> getAllProducts(Long categoryId, String keyword, Pageable pageable);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}
