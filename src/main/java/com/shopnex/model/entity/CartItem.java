package com.shopnex.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a single line item inside a shopping cart.
 * Tracks which product was added and how many units are desired.
 */
@Entity
@Table(name = "cart_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The cart this item belongs to */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    /** The product being added to the cart */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Number of units the user wants to purchase */
    @Column(nullable = false)
    private Integer quantity;
}
