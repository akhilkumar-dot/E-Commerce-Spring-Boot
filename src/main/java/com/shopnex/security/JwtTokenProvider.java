package com.shopnex.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Utility class for JWT token operations in ShopNex.
 * Handles token generation, validation, and claim extraction.
 */
@Component
public class JwtTokenProvider {

    @Value("${shopnex.jwt.secret}")
    private String jwtSecret;

    @Value("${shopnex.jwt.expiration-ms}")
    private long jwtExpirationMs;

    /**
     * Build the signing key from the configured secret.
     * Uses HMAC-SHA256 algorithm.
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Generate a signed JWT token for the authenticated user.
     * Embeds the user's email as the subject and the expiration time.
     *
     * @param userDetails Spring Security user details
     * @return signed JWT string
     */
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername())     // email is the username
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extract the subject (email) from a JWT token.
     *
     * @param token the JWT string
     * @return the user's email
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Validate a JWT token against the user details.
     * Checks both the subject match and token expiry.
     *
     * @param token       the JWT string
     * @param userDetails the loaded user details
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    /** Check whether the token's expiration date has passed */
    private boolean isTokenExpired(String token) {
        return parseClaims(token).getExpiration().before(new Date());
    }

    /** Parse and return all claims from the token */
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
