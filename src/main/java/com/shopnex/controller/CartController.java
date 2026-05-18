package com.shopnex.controller;

import com.shopnex.dto.request.CartItemRequest;
import com.shopnex.dto.response.CartResponse;
import com.shopnex.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for shopping cart operations.
 * All endpoints require authentication (CUSTOMER role).
 * The authenticated user's email is extracted from the JWT via @AuthenticationPrincipal.
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * GET /api/cart — Authenticated
     * View the current user's cart with item details and grand total.
     */
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(cartService.getCart(userDetails.getUsername()));
    }

    /**
     * POST /api/cart/items — Authenticated
     * Add a product to the cart.
     * If the product already exists in the cart, its quantity is incremented.
     */
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(
                cartService.addItemToCart(userDetails.getUsername(), request));
    }

    /**
     * PUT /api/cart/items/{itemId} — Authenticated
     * Update the quantity of a specific cart item.
     */
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(
                cartService.updateCartItem(userDetails.getUsername(), itemId, request));
    }

    /**
     * DELETE /api/cart/items/{itemId} — Authenticated
     * Remove a specific item from the cart.
     */
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(
                cartService.removeItemFromCart(userDetails.getUsername(), itemId));
    }
}
