package com.irctc.userservice.entity;

import jakarta.persistence.*;

// @Entity: Configures this Java class as a JPA Persistent Entity mapping to a MySQL database table
@Entity
// @Table: Associates this class properties with MySQL 'user_profiles' table (db_user)
@Table(name = "user_profiles")
public class UserProfile {

    // Unique auto-increment profile record identifier
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique username index linked to corresponding credentials entry in db_auth
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    // User first name
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    // User last name
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    // Getter for profile ID
    public Long getId() {
        return id;
    }

    // Setter for profile ID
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

    // Getter for first name
    public String getFirstName() {
        return firstName;
    }

    // Setter for first name
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    // Getter for last name
    public String getLastName() {
        return lastName;
    }

    // Setter for last name
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}
