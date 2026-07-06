package com.familyvault.model;

import java.io.Serializable;

/**
 * PasswordItem is a data model class that represents a single password entry.
 * It implements Serializable to allow its instances to be passed between activities.
 */
public class PasswordItem implements Serializable {
    // A unique identifier for the password entry.
    private String id;
    // The title or name of the service (e.g., "Facebook", "Wi-Fi Home").
    private String title;
    // The username associated with the password.
    private String username;
    // The actual password string.
    private String password;
    // The unique ID of the user who created this password entry.
    private String ownerId;
    // The full name of the user who created this entry.
    private String ownerName;
    // The category of the password (e.g., "Website", "Email", "Bank Account").
    private String category;
    // A flag to determine if the password is private (visible only to the owner) or public (visible to all family members).
    private boolean isPrivate;
    // A flag used in the adapter to track if the password text is currently visible or hidden.
    private boolean isPasswordVisible;

    /**
     * Default constructor.
     */
    public PasswordItem() {}

    /**
     * Constructor to create a new password item with essential details.
     */
    public PasswordItem(String id, String title, String username, String password, String ownerId, String ownerName) {
        this.id = id;
        this.title = title;
        this.username = username;
        this.password = password;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.isPasswordVisible = false; // Password is hidden by default.
    }

    // --- Getters and Setters for all fields ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }

    public boolean isPasswordVisible() {
        return isPasswordVisible;
    }

    public void setPasswordVisible(boolean passwordVisible) {
        isPasswordVisible = passwordVisible;
    }
}
