package com.shopnex.controller;

import com.shopnex.dto.request.OrderStatusUpdateRequest;
import com.shopnex.dto.request.ProductRequest;
import com.shopnex.dto.response.OrderResponse;
import com.shopnex.dto.response.ProductResponse;
import com.shopnex.service.OrderService;
import com.shopnex.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Admin Panel operations.
 * All endpoints in this controller require ADMIN role.
 *
 * Provides:
 *  - Product management (CRUD)
 *  - Order management (view all, update status)
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;

    // ========================
    //  PRODUCT MANAGEMENT
    // ========================

    /**
     * POST /api/admin/products
     * Create a new product listing.
     */
    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(request));
    }

    /**
     * PUT /api/admin/products/{id}
     * Update an existing product's details.
     */
    @PutMapping("/products/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    /**
     * DELETE /api/admin/products/{id}
     * Remove a product from the catalog.
     */
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ========================
    //  ORDER MANAGEMENT
    // ========================

    /**
     * GET /api/admin/orders
     * Retrieve all orders across all users with pagination.
     *
     * Query params:
     *   page    — zero-based page index (default: 0)
     *   size    — page size (default: 20)
     *   sortBy  — field to sort by (default: createdAt)
     *   sortDir — asc or desc (default: desc)
     */
    @GetMapping("/orders")
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    /**
     * GET /api/admin/orders/{id}
     * View a specific order by ID (admin can view any order).
     * Delegates to order service with the admin's email;
     * ownership check is bypassed for admins via separate admin endpoint.
     */
    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        // Admin can view any order; we pass a null email check bypass
        // by retrieving directly from the service's admin-capable method
        Page<OrderResponse> allOrders = orderService.getAllOrders(
                PageRequest.of(0, Integer.MAX_VALUE));
        OrderResponse order = allOrders.getContent().stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new com.shopnex.exception.ResourceNotFoundException(
                        "Order", "id", id));
        return ResponseEntity.ok(order);
    }

    /**
     * PATCH /api/admin/orders/{id}/status
     * Update the lifecycle status of an order.
     * Valid transitions: PENDING → CONFIRMED → SHIPPED → DELIVERED
     * Any order can be set to CANCELLED (except already DELIVERED/CANCELLED).
     */
    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }
}
