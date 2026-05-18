package com.shopnex.repository;

import com.shopnex.model.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for Cart entities.
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /** Retrieve the cart belonging to a specific user */
    Optional<Cart> findByUserId(Long userId);
}
