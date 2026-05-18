package com.shopnex.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Represents a product listed in the ShopNex store.
 * Contains pricing, inventory, and category association.
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Display name of the product */
    @Column(nullable = false)
    private String name;

    /** Detailed description of the product */
    @Column(length = 1000)
    private String description;

    /** Unit price; uses BigDecimal for monetary precision */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** Available units in inventory */
    @Column(nullable = false)
    private Integer stockQuantity;

    /** URL pointing to the product's primary image */
    private String imageUrl;

    /** Many products belong to one category */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}
