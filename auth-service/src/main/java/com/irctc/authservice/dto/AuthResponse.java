package com.irctc.authservice.dto;

// DTO (Data Transfer Object) class wrapping access and refresh token response structure returned upon login
public class AuthResponse {
    // JWT Access Token used to authenticate requests in subsequent gateway operations (15m TTL)
    private String accessToken;
    
    // JWT Refresh Token used to request a new access token when it expires (30d TTL)
    private String refreshToken;

    // Constructor to quickly instantiate DTO response payload
    public AuthResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    // Getter for JWT access token
    public String getAccessToken() { return accessToken; }
    
    // Setter for JWT access token
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    
    // Getter for JWT refresh token
    public String getRefreshToken() { return refreshToken; }
    
    // Setter for JWT refresh token
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
}
