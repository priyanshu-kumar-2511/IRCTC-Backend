package com.irctc.userservice.repository;

import com.irctc.userservice.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// JpaRepository<UserProfile, Long>: Spring Data JPA repository mapping standard SQL operations to user_profiles table (db_user)
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    
    // Find UserProfile record matching unique username index
    Optional<UserProfile> findByUsername(String username);
}
