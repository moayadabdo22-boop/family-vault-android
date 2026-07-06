package com.familyvault.model;

import java.io.Serializable;

/**
 * User is a data model class that represents a single user of the app.
 * It implements Serializable to allow its instances to be passed between activities via Intents.
 */
public class User implements Serializable {
    // A unique identifier for the user.
    private String id;
    // The user's full name.
    private String fullName;
    // The user's email address, used for login.
    private String email;
    // The user's password.
    private String password;
    // The user's role within the family (e.g., Parent, Child).
    private String role;
    // The user's gender.
    private String gender;
    // The unique code of the family the user belongs to.
    private String familyCode;
    // A count of the number of tasks this user has completed.
    private int completedTasks;
    // Base64 encoded string or URI for the profile picture.
    private String profileImage;

    /**
     * Default constructor.
     */
    public User() {}

    /**
     * Constructor to create a new user with essential details.
     */
    public User(String id, String fullName, String email, String password, String role, String gender) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.gender = gender;
        this.completedTasks = 0; // Initialize completed tasks to zero.
    }

    // --- Getters and Setters for all fields ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getFamilyCode() {
        return familyCode;
    }

    public void setFamilyCode(String familyCode) {
        this.familyCode = familyCode;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(int completedTasks) {
        this.completedTasks = completedTasks;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    /**
     * A convenience method to increment the user's completed task count.
     */
    public void incrementCompletedTasks() {
        this.completedTasks++;
    }
}
