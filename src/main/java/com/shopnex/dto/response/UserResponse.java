package com.shopnex.dto.response;

import com.shopnex.model.entity.Role;
import lombok.Data;

/**
 * Response DTO representing a user's public profile.
 * Password is deliberately excluded.
 */
@Data
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
}
