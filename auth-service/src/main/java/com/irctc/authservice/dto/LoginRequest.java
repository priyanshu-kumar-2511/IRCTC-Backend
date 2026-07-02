package com.irctc.authservice.dto;

// DTO (Data Transfer Object) class mapping user login request data payload
public class LoginRequest {
    // Registered unique username identifier
    private String username;
    
    // Plain text password to check against hashed storage
    private String password;
    
    // Unique session ID associated with the generated CAPTCHA question in Redis
    private String captchaSession;
    
    // User response/solution to the CAPTCHA question
    private String captchaValue;

    // Getter for username
    public String getUsername() { return username; }
    
    // Setter for username
    public void setUsername(String username) { this.username = username; }
    
    // Getter for password
    public String getPassword() { return password; }
    
    // Setter for password
    public void setPassword(String password) { this.password = password; }
    
    // Getter for CAPTCHA session UUID
    public String getCaptchaSession() { return captchaSession; }
    
    // Setter for CAPTCHA session UUID
    public void setCaptchaSession(String captchaSession) { this.captchaSession = captchaSession; }
    
    // Getter for CAPTCHA solution value
    public String getCaptchaValue() { return captchaValue; }
    
    // Setter for CAPTCHA solution value
    public void setCaptchaValue(String captchaValue) { this.captchaValue = captchaValue; }
}
