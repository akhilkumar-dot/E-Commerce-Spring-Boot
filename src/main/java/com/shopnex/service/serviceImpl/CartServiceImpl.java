package com.shopnex.service.serviceImpl;

import com.shopnex.dto.request.CartItemRequest;
import com.shopnex.dto.response.CartItemResponse;
import com.shopnex.dto.response.CartResponse;
import com.shopnex.exception.BadRequestException;
import com.shopnex.exception.ResourceNotFoundException;
import com.shopnex.exception.UnauthorizedException;
import com.shopnex.model.entity.Cart;
import com.shopnex.model.entity.CartItem;
import com.shopnex.model.entity.Product;
import com.shopnex.model.entity.User;
import com.shopnex.repository.CartItemRepository;
import com.shopnex.repository.CartRepository;
import com.shopnex.repository.ProductRepository;
import com.shopnex.repository.UserRepository;
import com.shopnex.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link CartService}.
 * Manages per-user cart lifecycle: add, update, remove, clear.
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /** Retrieve the cart of the authenticated user and build the response DTO */
    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(String userEmail) {
        Cart cart = getCartByEmail(userEmail);
        return buildCartResponse(cart);
    }

    /**
     * Add a product to the cart.
     *
     * Business rule: if the product is already in the cart,
     * increment quantity rather than creating a duplicate entry.
     * Also validates that enough stock is available.
     */
    @Override
    @Transactional
    public CartResponse addItemToCart(String userEmail, CartItemRequest request) {
        Cart cart = getCartByEmail(userEmail);
        Product product = findProductOrThrow(request.getProductId());

        // Stock availability check
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException(
                    "Insufficient stock. Available: " + product.getStockQuantity());
        }

        // Check for existing cart item to avoid duplicates
        cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .ifPresentOrElse(
                        existing -> {
                            // Validate total quantity won't exceed stock
                            int newQty = existing.getQuantity() + request.getQuantity();
                            if (newQty > product.getStockQuantity()) {
                                throw new BadRequestException(
                                        "Cannot add " + request.getQuantity() +
                                        " more units. Only " + product.getStockQuantity() + " in stock.");
                            }
                            existing.setQuantity(newQty);
                            cartItemRepository.save(existing);
                        },
                        () -> {
                            // New product in cart — create a new CartItem
                            CartItem newItem = CartItem.builder()
                                    .cart(cart)
                                    .product(product)
                                    .quantity(request.getQuantity())
                                    .build();
                            cart.getItems().add(newItem);
                            cartItemRepository.save(newItem);
                        }
                );

        return buildCartResponse(getCartByEmail(userEmail));
    }

    /**
     * Update the quantity of an existing cart item.
     * Validates ownership and stock availability.
     */
    @Override
    @Transactional
    public CartResponse updateCartItem(String userEmail, Long cartItemId, CartItemRequest request) {
        Cart cart = getCartByEmail(userEmail);
        CartItem item = findCartItemOrThrow(cartItemId);

        // Security: ensure the item belongs to this user's cart
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new UnauthorizedException("Cart item does not belong to your cart.");
        }

        // Validate against current stock
        if (request.getQuantity() > item.getProduct().getStockQuantity()) {
            throw new BadRequestException(
                    "Insufficient stock. Available: " + item.getProduct().getStockQuantity());
        }

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
        return buildCartResponse(getCartByEmail(userEmail));
    }

    /**
     * Remove a single item from the cart.
     * Validates that the item belongs to the requesting user.
     */
    @Override
    @Transactional
    public CartResponse removeItemFromCart(String userEmail, Long cartItemId) {
        Cart cart = getCartByEmail(userEmail);
        CartItem item = findCartItemOrThrow(cartItemId);

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new UnauthorizedException("Cart item does not belong to your cart.");
        }

        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return buildCartResponse(getCartByEmail(userEmail));
    }

    /** Remove all items from the cart — called after successful order placement */
    @Override
    @Transactional
    public void clearCart(String userEmail) {
        Cart cart = getCartByEmail(userEmail);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    // ---- Private helpers ----

    private User findUserOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private Cart getCartByEmail(String email) {
        User user = findUserOrThrow(email);
        return cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", user.getId()));
    }

    private Product findProductOrThrow(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
    }

    private CartItem findCartItemOrThrow(Long itemId) {
        return cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));
    }

    /**
     * Convert a Cart entity into the CartResponse DTO.
     * Computes per-item subtotals and the cart grand total.
     */
    private CartResponse buildCartResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream().map(item -> {
            CartItemResponse r = new CartItemResponse();
            r.setId(item.getId());
            r.setProductId(item.getProduct().getId());
            r.setProductName(item.getProduct().getName());
            r.setProductImageUrl(item.getProduct().getImageUrl());
            r.setUnitPrice(item.getProduct().getPrice());
            r.setQuantity(item.getQuantity());
            r.setSubtotal(item.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
            return r;
        }).collect(Collectors.toList());

        BigDecimal grandTotal = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CartResponse response = new CartResponse();
        response.setCartId(cart.getId());
        response.setUserId(cart.getUser().getId());
        response.setItems(itemResponses);
        response.setGrandTotal(grandTotal);
        response.setTotalItems(itemResponses.size());
        return response;
    }
}
