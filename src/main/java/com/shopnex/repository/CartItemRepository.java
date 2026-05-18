package com.shopnex.repository;

import com.shopnex.model.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for CartItem entities.
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * Find a specific item in a cart by cart ID and product ID.
     * Used to detect duplicates and update quantity instead of creating new items.
     */
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
}
