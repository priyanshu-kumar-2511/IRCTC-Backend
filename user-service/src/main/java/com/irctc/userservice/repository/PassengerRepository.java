package com.irctc.userservice.repository;

import com.irctc.userservice.entity.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// JpaRepository<Passenger, Long>: Spring Data JPA repository mapping standard SQL operations to user_passengers table (db_user)
public interface PassengerRepository extends JpaRepository<Passenger, Long> {
    
    // Find all saved passengers entries registered under the target userProfileId
    List<Passenger> findByUserProfileId(Long userProfileId);
}
