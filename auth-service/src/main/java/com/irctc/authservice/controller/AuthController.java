package com.irctc.authservice.controller;

import com.irctc.authservice.dto.AuthResponse;
import com.irctc.authservice.dto.LoginRequest;
import com.irctc.authservice.dto.RegisterRequest;
import com.irctc.authservice.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// @RestController: Combined annotation of @Controller and @ResponseBody, marks class as REST controller
@RestController
// @RequestMapping: Map web requests to class methods, base URL for this controller is /api/v1/auth
@RequestMapping("/api/v1/auth")
public class AuthController {

    // Inject the business logic authService instance
    private final AuthService authService;

    // Constructor injection: Autowire AuthService dependency
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // HTTP GET mapping to retrieve a new visual/text math CAPTCHA puzzle
    @GetMapping("/captcha")
    public ResponseEntity<Map<String, String>> getCaptcha() {
        // Returns the captcha question and sessionId inside standard HTTP 200 OK wrapper
        return ResponseEntity.ok(authService.generateCaptcha());
    }

    // HTTP POST mapping to handle new registrations
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        // Call service to register the credentials and sync profile to User Service
        authService.register(request);
        return ResponseEntity.ok("User registered successfully");
    }

    // HTTP POST mapping to handle user login authentication
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        // Authenticate credentials, check CAPTCHA, and return JWT Access/Refresh tokens
        AuthResponse response = authService.login(
                request.getUsername(),
                request.getPassword(),
                request.getCaptchaSession(),
                request.getCaptchaValue()
        );
        return ResponseEntity.ok(response);
    }

    // HTTP POST mapping to handle user signout/logout
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        // Extract token from standard "Bearer <token>" header format
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Put the access token in Redis blacklist to block any subsequent gateways routing calls
            authService.logout(authHeader.substring(7));
        }
        return ResponseEntity.ok("Logged out successfully");
    }
}
