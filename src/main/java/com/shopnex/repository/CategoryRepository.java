package com.shopnex.repository;

import com.shopnex.model.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for Category entities.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Check for duplicate category names before saving */
    boolean existsByNameIgnoreCase(String name);

    Optional<Category> findByNameIgnoreCase(String name);
}
