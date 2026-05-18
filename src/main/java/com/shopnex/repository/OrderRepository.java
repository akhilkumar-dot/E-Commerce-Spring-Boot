package com.shopnex.repository;

import com.shopnex.model.entity.Order;
import com.shopnex.model.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Data access layer for Order entities.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Retrieve all orders for a specific customer, sorted by date.
     * Used for order history endpoint.
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Admin: paginated view of all orders filtered by status.
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /**
     * Admin: retrieve all orders with pagination.
     */
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
