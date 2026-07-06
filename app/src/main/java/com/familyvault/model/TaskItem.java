package com.familyvault.model;

import java.io.Serializable;

/**
 * TaskItem is a data model class that represents a single daily task for a user.
 * It implements Serializable to allow its instances to be passed between activities via Intents.
 */
public class TaskItem implements Serializable {
    private String id;
    private String title;
    private String ownerId;
    private String ownerName;
    private boolean isCompleted;
    private long createdAt;
    private long completedAt;
    private long reminderTime;
    private String date; // Start date (YYYY-MM-DD)
    private String familyCode;
    
    // New fields for recurring tasks
    private boolean isRecurring; // If true, the task repeats
    private String endDate;      // End date for the recurring task (YYYY-MM-DD)

    public TaskItem() {
        this.isCompleted = false;
        this.createdAt = System.currentTimeMillis();
        this.completedAt = 0;
        this.reminderTime = 0;
        this.isRecurring = false;
    }

    public TaskItem(String id, String title, String ownerId, String ownerName, String date) {
        this.id = id;
        this.title = title;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.date = date;
        this.isCompleted = false;
        this.createdAt = System.currentTimeMillis();
        this.completedAt = 0;
        this.reminderTime = 0;
        this.isRecurring = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) {
        isCompleted = completed;
        if (completed) this.completedAt = System.currentTimeMillis();
    }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }
    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getFamilyCode() { return familyCode; }
    public void setFamilyCode(String familyCode) { this.familyCode = familyCode; }
    
    public boolean isRecurring() { return isRecurring; }
    public void setRecurring(boolean recurring) { isRecurring = recurring; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
}
