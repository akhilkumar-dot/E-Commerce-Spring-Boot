package com.shopnex.repository;

import com.shopnex.model.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Data access layer for Product entities.
 * Supports paginated queries for the product listing endpoint.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Retrieve all products in a given category with pagination.
     * Used to filter products by category on the storefront.
     */
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * Search products by name containing a keyword (case-insensitive).
     * Supports the product search feature.
     */
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
}
