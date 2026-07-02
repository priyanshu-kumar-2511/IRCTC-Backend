package com.irctc.authservice.entity;

import jakarta.persistence.*;

// @Entity: Marks this class as a JPA (Java Persistence API) Entity mapped to a MySQL database table
@Entity
// @Table: Specifies the name of the database table that this entity maps to
@Table(name = "users_credentials")
public class UserCredentials {

    // @Id: Defines the primary key field of the database table
    @Id
    // @GeneratedValue: Configures auto-increment strategy (auto-incremented by MySQL)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column: Defines mapping parameters (unique username, not null, max 50 chars)
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    // Defines mapping for password hash (not null, max 255 chars for BCrypt hash storage)
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    // Defines mapping for email (unique email, not null, max 100 chars)
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    // Defines mapping for user roles (not null, e.g. "ROLE_USER,ROLE_ADMIN")
    @Column(nullable = false, length = 100)
    private String roles; // e.g. "ROLE_USER"

    // Getter for primary key ID
    public Long getId() {
        return id;
    }

    // Setter for primary key ID
    public void setId(Long id) {
        this.id = id;
    }

    // Getter for username
    public String getUsername() {
        return username;
    }

    // Setter for username
    public void setUsername(String username) {
        this.username = username;
    }

    // Getter for BCrypt password hash
    public String getPasswordHash() {
        return passwordHash;
    }

    // Setter for BCrypt password hash
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // Getter for email
    public String getEmail() {
        return email;
    }

    // Setter for email
    public void setEmail(String email) {
        this.email = email;
    }

    // Getter for roles string
    public String getRoles() {
        return roles;
    }

    // Setter for roles string
    public void setRoles(String roles) {
        this.roles = roles;
    }
}
