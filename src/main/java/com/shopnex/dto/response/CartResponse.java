package com.shopnex.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for the user's full shopping cart.
 * Includes all items and a computed grand total.
 */
@Data
public class CartResponse {
    private Long cartId;
    private Long userId;
    private List<CartItemResponse> items;
    private BigDecimal grandTotal;
    private Integer totalItems;
}
