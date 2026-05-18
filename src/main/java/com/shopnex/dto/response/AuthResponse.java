package com.shopnex.dto.response;

import com.shopnex.model.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Response DTO returned after a successful authentication (login or register).
 * Contains the JWT bearer token and basic user information.
 */
@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String name;
    private String email;
    private Role role;

    public AuthResponse(String token, Long userId, String name, String email, Role role) {
        this.token = token;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
    }
}
