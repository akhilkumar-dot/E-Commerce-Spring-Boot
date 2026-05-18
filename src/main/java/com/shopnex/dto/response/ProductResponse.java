package com.shopnex.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Response DTO for a product, including its category details.
 */
@Data
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private String imageUrl;
    private CategoryResponse category;
}
