package com.shopnex.repository;

import com.shopnex.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for User entities.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Find a user by their unique email address (used for authentication) */
    Optional<User> findByEmail(String email);

    /** Check if an email already exists before registration */
    boolean existsByEmail(String email);
}
