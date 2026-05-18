package com.shopnex.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a product category (e.g., Electronics, Clothing).
 * Each category can contain multiple products.
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique category name */
    @Column(nullable = false, unique = true)
    private String name;

    /** Optional description of what this category covers */
    private String description;
}
