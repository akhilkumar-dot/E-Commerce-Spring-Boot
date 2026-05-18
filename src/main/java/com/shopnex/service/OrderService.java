package com.shopnex.service;

import com.shopnex.dto.request.OrderStatusUpdateRequest;
import com.shopnex.dto.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service contract for order placement and management.
 */
public interface OrderService {

    /** Place an order from the current user's cart */
    OrderResponse placeOrder(String userEmail);

    /** Get the authenticated user's full order history */
    List<OrderResponse> getMyOrders(String userEmail);

    /** Get a specific order by ID (user can only see their own) */
    OrderResponse getOrderById(Long orderId, String userEmail);

    // ---- Admin operations ----

    /** Admin: paginated list of all orders */
    Page<OrderResponse> getAllOrders(Pageable pageable);

    /** Admin: update the status of any order */
    OrderResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest request);
}
