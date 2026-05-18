package com.shopnex.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Response DTO for a single item within an order.
 */
@Data
public class OrderItemResponse {
    private Long id;
    private Long productId;
    private String productName;
    private String productImageUrl;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
    private BigDecimal subtotal;
}
