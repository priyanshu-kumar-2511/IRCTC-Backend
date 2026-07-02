package com.irctc.userservice.entity;

import jakarta.persistence.*;

// @Entity: Configures this Java class as a JPA Persistent Entity mapping to a MySQL database table
@Entity
// @Table: Maps entity properties to database user_passengers table (db_user)
@Table(name = "user_passengers")
public class Passenger {

    // Unique passenger record database identifier
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Foreign key equivalent: links passenger to the parent UserProfile ID in
    // user_profiles table
    @Column(name = "user_profile_id", nullable = false)
    private Long userProfileId;

    // Passenger name
    @Column(nullable = false, length = 100)
    private String name;

    // Passenger age
    @Column(nullable = false)
    private Integer age;

    // Passenger gender (e.g. Male, Female)
    @Column(nullable = false, length = 10)
    private String gender;

    // Getter for passenger ID
    public Long getId() {
        return id;
    }

    // Setter for passenger ID
    public void setId(Long id) {
        this.id = id;
    }

    // Getter for parent user profile ID
    public Long getUserProfileId() {
        return userProfileId;
    }

    // Setter for parent user profile ID
    public void setUserProfileId(Long userProfileId) {
        this.userProfileId = userProfileId;
    }

    // Getter for passenger name
    public String getName() {
        return name;
    }

    // Setter for passenger name
    public void setName(String name) {
        this.name = name;
    }

    // Getter for passenger age
    public Integer getAge() {
        return age;
    }

    // Setter for passenger age
    public void setAge(Integer age) {
        this.age = age;
    }

    // Getter for passenger gender
    public String getGender() {
        return gender;
    }

    // Setter for passenger gender
    public void setGender(String gender) {
        this.gender = gender;
    }

}
