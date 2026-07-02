package com.irctc.userservice.controller;

import com.irctc.userservice.entity.Passenger;
import com.irctc.userservice.entity.UserProfile;
import com.irctc.userservice.repository.PassengerRepository;
import com.irctc.userservice.repository.UserProfileRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// @RestController: Marks the class as a Spring REST controller, handling HTTP endpoints
@RestController
// @RequestMapping: Map base path URL prefix to /api/v1/users for all operations here
@RequestMapping("/api/v1/users")
public class UserController {

    // JPA repositories managing MySQL user_profiles and user_passengers tables (db_user)
    private final UserProfileRepository userProfileRepository;
    private final PassengerRepository passengerRepository;

    // Constructor injection: Autowiring JPA data layers dependency
    public UserController(UserProfileRepository userProfileRepository, PassengerRepository passengerRepository) {
        this.userProfileRepository = userProfileRepository;
        this.passengerRepository = passengerRepository;
    }

    // HTTP POST mapping called internally by auth-service to sync new profile registrations
    @PostMapping("/profile/sync")
    public ResponseEntity<Void> syncProfile(@RequestBody Map<String, String> syncData) {
        String username = syncData.get("username");
        String firstName = syncData.get("firstName");
        String lastName = syncData.get("lastName");

        // Instantiate UserProfile object mapping user_profiles table record
        UserProfile profile = new UserProfile();
        profile.setUsername(username);
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        userProfileRepository.save(profile);

        // Returns HTTP 200 OK with no response body
        return ResponseEntity.ok().build();
    }

    // HTTP GET mapping to retrieve the profile details of the currently logged-in user
    @GetMapping("/profile")
    // @RequestHeader: Extract X-User-Id custom header injected by the API gateway filter
    public ResponseEntity<UserProfile> getProfile(@RequestHeader("X-User-Id") String username) {
        // Query profile from database (db_user) using username and return HTTP 404 if not found
        return userProfileRepository.findByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // HTTP GET mapping to retrieve the saved travelers/passenger master list of the logged-in user
    @GetMapping("/passengers")
    public ResponseEntity<List<Passenger>> getPassengers(@RequestHeader("X-User-Id") String username) {
        // Query user profile first to retrieve primary userProfileId
        UserProfile profile = userProfileRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found"));
        // Query and return the master list of passengers saved under this profile
        return ResponseEntity.ok(passengerRepository.findByUserProfileId(profile.getId()));
    }

    // HTTP POST mapping to add a new passenger to the logged-in user's saved master list
    @PostMapping("/passengers")
    public ResponseEntity<Passenger> addPassenger(@RequestHeader("X-User-Id") String username, @RequestBody Passenger passenger) {
        // Query user profile first to get primary userProfileId
        UserProfile profile = userProfileRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found"));
        // Bind the passenger profile to this user's primary profile id
        passenger.setUserProfileId(profile.getId());
        // Save to database (db_user.user_passengers) and return the persisted object with its generated id
        return ResponseEntity.ok(passengerRepository.save(passenger));
    }

    // HTTP GET mapping restricting access to Admin role to fetch list of all registered users
    @GetMapping("/admin/list")
    public ResponseEntity<List<UserProfile>> getAllProfiles(@RequestHeader("X-User-Roles") String roles) {
        // Check gateway security context roles claim header
        if (!roles.contains("ROLE_ADMIN")) {
            // Return Forbidden response if roles claims doesn't contain ROLE_ADMIN
            return ResponseEntity.status(403).build();
        }
        // Admin-verified: retrieve all profiles records in database
        return ResponseEntity.ok(userProfileRepository.findAll());
    }
}
