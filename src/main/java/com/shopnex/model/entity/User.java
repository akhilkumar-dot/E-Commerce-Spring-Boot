package com.shopnex.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a registered user in ShopNex.
 * Users can have one of two roles: CUSTOMER or ADMIN.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full name of the user */
    @Column(nullable = false)
    private String name;

    /** Unique email used for authentication */
    @Column(nullable = false, unique = true)
    private String email;

    /** BCrypt-hashed password */
    @Column(nullable = false)
    private String password;

    /** Role controlling access permissions */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Bidirectional relationship: each user owns one cart */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Cart cart;
}
