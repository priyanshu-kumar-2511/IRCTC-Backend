package com.irctc.authservice.repository;

import com.irctc.authservice.entity.UserCredentials;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// JpaRepository<UserCredentials, Long>: Interfaces with Spring Data JPA to provide standard CRUD operations for users_credentials table
public interface UserCredentialsRepository extends JpaRepository<UserCredentials, Long> {
    
    // Find credentials record matching the unique username
    Optional<UserCredentials> findByUsername(String username);
    
    // Check if username entry already exists in table
    boolean existsByUsername(String username);
    
    // Check if email entry already exists in table
    boolean existsByEmail(String email);
}
