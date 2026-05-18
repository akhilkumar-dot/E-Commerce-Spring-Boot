package com.shopnex.service.serviceImpl;

import com.shopnex.dto.request.LoginRequest;
import com.shopnex.dto.request.RegisterRequest;
import com.shopnex.dto.response.AuthResponse;
import com.shopnex.exception.BadRequestException;
import com.shopnex.model.entity.Cart;
import com.shopnex.model.entity.Role;
import com.shopnex.model.entity.User;
import com.shopnex.repository.CartRepository;
import com.shopnex.repository.UserRepository;
import com.shopnex.security.JwtTokenProvider;
import com.shopnex.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link AuthService}.
 * Handles user registration and JWT-based login.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    /**
     * Register a new customer account.
     *
     * Steps:
     * 1. Validate that the email is not already in use.
     * 2. Hash the password using BCrypt.
     * 3. Save the user with CUSTOMER role.
     * 4. Automatically create an empty cart for the new user.
     * 5. Generate and return a JWT token.
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Guard: reject duplicate emails
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException(
                    "Email '" + request.getEmail() + "' is already registered.");
        }

        // Build and persist the new user entity
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .build();
        user = userRepository.save(user);

        // Every new user gets an empty cart created automatically
        Cart cart = Cart.builder().user(user).build();
        cartRepository.save(cart);

        log.info("New user registered: {} ({})", user.getName(), user.getEmail());

        // Build Spring Security user details and generate token
        UserDetails userDetails = buildUserDetails(user);
        String token = jwtTokenProvider.generateToken(userDetails);

        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    /**
     * Authenticate an existing user and issue a JWT token.
     *
     * Spring Security's AuthenticationManager handles credential
     * verification and throws BadCredentialsException on failure.
     */
    @Override
    public AuthResponse login(LoginRequest request) {
        // Delegates to DaoAuthenticationProvider → CustomUserDetailsService
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(userDetails);

        // Fetch user to include profile info in the response
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        log.info("User logged in: {}", user.getEmail());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    /** Build a minimal Spring Security UserDetails from our User entity */
    private UserDetails buildUserDetails(User user) {
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}
