package com.irctc.authservice.dto;

// DTO (Data Transfer Object) class representing user registration input payload from API requests
public class RegisterRequest {
    // Unique identifier username requested by the user
    private String username;
    
    // Plain text password requested by the user (hashed later inside service)
    private String password;
    
    // User email address
    private String email;
    
    // User first name (sent to user-service to build the profile)
    private String firstName;
    
    // User last name (sent to user-service to build the profile)
    private String lastName;

    // Getter for username
    public String getUsername() { return username; }
    
    // Setter for username
    public void setUsername(String username) { this.username = username; }
    
    // Getter for password
    public String getPassword() { return password; }
    
    // Setter for password
    public void setPassword(String password) { this.password = password; }
    
    // Getter for email
    public String getEmail() { return email; }
    
    // Setter for email
    public void setEmail(String email) { this.email = email; }
    
    // Getter for first name
    public String getFirstName() { return firstName; }
    
    // Setter for first name
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    // Getter for last name
    public String getLastName() { return lastName; }
    
    // Setter for last name
    public void setLastName(String lastName) { this.lastName = lastName; }
}
