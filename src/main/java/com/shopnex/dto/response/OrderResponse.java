package com.shopnex.dto.response;

import com.shopnex.model.entity.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for a complete order, including all its items.
 */
@Data
public class OrderResponse {
    private Long id;
    private Long userId;
    private String customerName;
    private List<OrderItemResponse> orderItems;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
