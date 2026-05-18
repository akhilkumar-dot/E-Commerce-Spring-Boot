package com.shopnex.dto.request;

import com.shopnex.model.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for admin to update the status of an existing order.
 */
@Data
public class OrderStatusUpdateRequest {

    @NotNull(message = "Order status is required")
    private OrderStatus status;
}
