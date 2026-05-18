package com.shopnex.service;

import com.shopnex.dto.request.LoginRequest;
import com.shopnex.dto.request.RegisterRequest;
import com.shopnex.dto.response.AuthResponse;

/**
 * Service contract for authentication operations.
 */
public interface AuthService {

    /** Register a new customer and return a JWT token */
    AuthResponse register(RegisterRequest request);

    /** Authenticate an existing user and return a JWT token */
    AuthResponse login(LoginRequest request);
}
