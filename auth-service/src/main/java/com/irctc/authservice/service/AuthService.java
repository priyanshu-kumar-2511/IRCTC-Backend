package com.irctc.authservice.service;

import com.irctc.authservice.dto.AuthResponse;
import com.irctc.authservice.dto.RegisterRequest;
import com.irctc.authservice.entity.UserCredentials;
import com.irctc.authservice.repository.UserCredentialsRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.security.Key;
import java.util.*;
import java.util.concurrent.TimeUnit;

// @Service: Mark this class as a Spring Service, so Spring manages its lifecycle and handles injection
@Service
public class AuthService {

    // Repository to query and save credentials in the MySQL database (db_auth)
    private final UserCredentialsRepository repository;
    
    // BCrypt Password Encoder to hash and verify raw passwords
    private final PasswordEncoder passwordEncoder;
    
    // Redis Template to store CAPTCHA answers and blacklist logged-out tokens
    private final StringRedisTemplate redisTemplate;
    
    // Cryptographic HMAC-SHA Key used to sign JWT Access/Refresh tokens
    private final Key jwtKey;
    
    // Access token expiration duration loaded from central configurations (native properties)
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    // Refresh token expiration duration loaded from central configurations (native properties)
    @Value("${jwt.refreshExpiration}")
    private long refreshExpiration;

    // Constructor: Autowires and initializes all final dependency fields during app startup
    public AuthService(UserCredentialsRepository repository, PasswordEncoder passwordEncoder,
                       StringRedisTemplate redisTemplate, @Value("${jwt.secret}") String secret) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.redisTemplate = redisTemplate;
        // Decode the Base64 encoded secret key to generate the HMAC cryptographic key
        this.jwtKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    // Handles new user registration
    public void register(RegisterRequest request) {
        // Check if the username is already registered in db_auth
        if (repository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        // Check if the email address is already registered in db_auth
        if (repository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Map DTO credentials to UserCredentials database entity
        UserCredentials credentials = new UserCredentials();
        credentials.setUsername(request.getUsername());
        // Hash password before saving to database (BCrypt with strength 12)
        credentials.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        credentials.setEmail(request.getEmail());
        // Default role assigned to standard registrations is ROLE_USER
        credentials.setRoles("ROLE_USER");
        repository.save(credentials);

        // Synchronously call User Service to create the associated user profile
        try {
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> body = new HashMap<>();
            body.put("username", request.getUsername());
            body.put("firstName", request.getFirstName());
            body.put("lastName", request.getLastName());
            // POST request to User Service running on port 8082 to sync registration details
            restTemplate.postForObject("http://localhost:8082/api/v1/users/profile/sync", body, Void.class);
        } catch (Exception e) {
            // Log target synchronization failures but preserve the transaction
            System.err.println("User synchronization failed: " + e.getMessage());
        }
    }

    // Handles user login credential checks and token generation
    public AuthResponse login(String username, String password, String captchaSession, String captchaVal) {
        // Fetch CAPTCHA answer from Redis using the session key
        String storedCaptcha = redisTemplate.opsForValue().get("captcha:" + captchaSession);
        // Throw exception if CAPTCHA has expired or is incorrect
        if (storedCaptcha == null || !storedCaptcha.equals(captchaVal)) {
            throw new IllegalArgumentException("Invalid or expired CAPTCHA");
        }
        // Delete the CAPTCHA from Redis immediately to prevent replay attacks
        redisTemplate.delete("captcha:" + captchaSession);

        // Query UserCredentials from the MySQL database (db_auth)
        UserCredentials credentials = repository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        // Match password hashes using BCrypt match algorithm
        if (!passwordEncoder.matches(password, credentials.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        // Generate Access Token (15 mins TTL) and Refresh Token (30 days TTL) signed with HMAC-SHA256
        String accessToken = generateToken(credentials.getUsername(), credentials.getRoles(), jwtExpiration);
        String refreshToken = generateToken(credentials.getUsername(), credentials.getRoles(), refreshExpiration);

        return new AuthResponse(accessToken, refreshToken);
    }

    // Handles user logout by blacklisting the active Access Token
    public void logout(String token) {
        // Put Access Token in Redis cache as blacklisted until its natural expiration
        redisTemplate.opsForValue().set("blacklist:" + token, "true", jwtExpiration, TimeUnit.MILLISECONDS);
    }

    // Helper method to build and sign JWT claims
    private String generateToken(String username, String roles, long expirationMs) {
        return Jwts.builder()
                .setSubject(username) // Subject claim (user identification)
                .claim("roles", roles) // Custom roles claim
                .setIssuedAt(new Date()) // Issued time
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs)) // Expiration time
                .signWith(jwtKey, SignatureAlgorithm.HS256) // Sign using Key and SHA256 algorithm
                .compact();
    }

    // Generates a simple random math CAPTCHA and stores it in Redis
    public Map<String, String> generateCaptcha() {
        Random rand = new Random();
        int a = rand.nextInt(10) + 1; // Random number between 1 and 10
        int b = rand.nextInt(10) + 1; // Random number between 1 and 10
        String question = a + " + " + b; // Generate string question
        String answer = String.valueOf(a + b); // Answer to store in cache
        
        String sessionId = UUID.randomUUID().toString(); // Generate unique CAPTCHA session key
        // Store answer in Redis cache with a 2-minute TTL (Time To Live)
        redisTemplate.opsForValue().set("captcha:" + sessionId, answer, 2, TimeUnit.MINUTES);

        Map<String, String> captchaData = new HashMap<>();
        captchaData.put("session", sessionId);
        captchaData.put("question", question);
        return captchaData;
    }
}
