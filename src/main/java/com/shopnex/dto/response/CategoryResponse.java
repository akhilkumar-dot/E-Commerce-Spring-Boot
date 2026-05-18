package com.shopnex.dto.response;

import lombok.Data;

/**
 * Response DTO for a product category.
 */
@Data
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
}
