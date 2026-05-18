package com.shopnex.service;

import com.shopnex.dto.request.CartItemRequest;
import com.shopnex.dto.response.CartResponse;

/**
 * Service contract for shopping cart operations.
 */
public interface CartService {

    /** Retrieve the current user's cart */
    CartResponse getCart(String userEmail);

    /** Add a product to the cart, or increment quantity if already present */
    CartResponse addItemToCart(String userEmail, CartItemRequest request);

    /** Update the quantity of an existing cart item */
    CartResponse updateCartItem(String userEmail, Long cartItemId, CartItemRequest request);

    /** Remove a single item from the cart */
    CartResponse removeItemFromCart(String userEmail, Long cartItemId);

    /** Remove all items from the cart (used after order placement) */
    void clearCart(String userEmail);
}
