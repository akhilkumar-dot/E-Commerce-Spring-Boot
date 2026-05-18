package com.shopnex.service.serviceImpl;

import com.shopnex.dto.request.OrderStatusUpdateRequest;
import com.shopnex.dto.response.OrderItemResponse;
import com.shopnex.dto.response.OrderResponse;
import com.shopnex.exception.BadRequestException;
import com.shopnex.exception.ResourceNotFoundException;
import com.shopnex.exception.UnauthorizedException;
import com.shopnex.model.entity.*;
import com.shopnex.repository.*;
import com.shopnex.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link OrderService}.
 * Handles order placement from cart, history retrieval, and admin management.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    /**
     * Place an order from the current user's cart.
     *
     * Transactional flow:
     * 1. Load the user's cart and validate it is not empty.
     * 2. For each cart item, validate stock and snapshot price.
     * 3. Deduct stock from each product.
     * 4. Persist the order and its items.
     * 5. Clear the cart after successful checkout.
     */
    @Override
    @Transactional
    public OrderResponse placeOrder(String userEmail) {
        User user = findUserOrThrow(userEmail);
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", user.getId()));

        // Guard: cannot place an order with an empty cart
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your cart is empty. Add items before placing an order.");
        }

        // Build the order shell
        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        // Convert each cart item into an order item, deduct stock
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int requested = cartItem.getQuantity();

            // Final stock check at checkout time
            if (product.getStockQuantity() < requested) {
                throw new BadRequestException(
                        "Insufficient stock for '" + product.getName() +
                        "'. Available: " + product.getStockQuantity());
            }

            // Snapshot price at time of purchase (immutable order history)
            BigDecimal priceAtPurchase = product.getPrice();
            BigDecimal lineTotal = priceAtPurchase.multiply(BigDecimal.valueOf(requested));
            total = total.add(lineTotal);

            // Deduct inventory
            product.setStockQuantity(product.getStockQuantity() - requested);
            productRepository.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(requested)
                    .priceAtPurchase(priceAtPurchase)
                    .build();
            order.getOrderItems().add(orderItem);
        }

        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);

        // Clear the user's cart after successful checkout
        cart.getItems().clear();
        cartRepository.save(cart);

        log.info("Order #{} placed by {} — total: {}", savedOrder.getId(), userEmail, total);
        return toResponse(savedOrder);
    }

    /** Return all orders belonging to the authenticated user */
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String userEmail) {
        User user = findUserOrThrow(userEmail);
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific order by ID.
     * Customers can only view their own orders.
     */
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, String userEmail) {
        User user = findUserOrThrow(userEmail);
        Order order = findOrderOrThrow(orderId);

        // Ownership check — admins bypass this via separate endpoints
        if (!order.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You are not allowed to view this order.");
        }
        return toResponse(order);
    }

    /** Admin: retrieve all orders with pagination, newest first */
    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
    }

    /**
     * Admin: update the status of an order.
     * Validates logical status transitions are sensible
     * (e.g., cannot un-deliver an order).
     */
    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest request) {
        Order order = findOrderOrThrow(orderId);

        // Business rule: delivered or cancelled orders cannot be modified
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException(
                    "Cannot update status of an order that is already " + order.getStatus() + ".");
        }

        order.setStatus(request.getStatus());
        log.info("Order #{} status updated to {}", orderId, request.getStatus());
        return toResponse(orderRepository.save(order));
    }

    // ---- Private helpers ----

    private User findUserOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private Order findOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
    }

    /** Map an Order entity and its items to the response DTO */
    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream().map(item -> {
            OrderItemResponse r = new OrderItemResponse();
            r.setId(item.getId());
            r.setProductId(item.getProduct().getId());
            r.setProductName(item.getProduct().getName());
            r.setProductImageUrl(item.getProduct().getImageUrl());
            r.setQuantity(item.getQuantity());
            r.setPriceAtPurchase(item.getPriceAtPurchase());
            r.setSubtotal(item.getPriceAtPurchase()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
            return r;
        }).collect(Collectors.toList());

        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUser().getId());
        response.setCustomerName(order.getUser().getName());
        response.setOrderItems(itemResponses);
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        return response;
    }
}
