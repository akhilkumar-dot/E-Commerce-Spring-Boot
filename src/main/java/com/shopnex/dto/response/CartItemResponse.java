package com.shopnex.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Response DTO for a single item inside a cart.
 */
@Data
public class CartItemResponse {
    private Long id;
    private Long productId;
    private String productName;
    private String productImageUrl;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
}
