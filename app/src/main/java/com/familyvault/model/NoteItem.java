package com.familyvault.model;

import java.io.Serializable;

/**
 * NoteItem is a data model class that represents a single note or request within the family.
 * It implements Serializable to allow its instances to be passed between activities via Intents.
 */
public class NoteItem implements Serializable {
    // A unique identifier for the note.
    private String id;
    // The title of the note.
    private String title;
    // The main content or description of the note.
    private String content;
    // The unique ID of the user who created the note.
    private String ownerId;
    // The full name of the user who created the note.
    private String ownerName;
    // The current status of the note (0: New, 1: In Progress, 2: Completed).
    private int status;
    // The name of the family member who is currently working on or has completed the note/request.
    private String executorName;
    // The timestamp (in milliseconds) of when the note was created.
    private long createdAt;
    // The date for which the note is scheduled, in "YYYY-MM-DD" format.
    private String date;
    // A specific time for a reminder notification, in milliseconds.
    private long reminderTime;
    // The unique code of the family this note belongs to.
    private String familyCode;

    /**
     * Default constructor. Initializes a new note with a default status and creation timestamp.
     */
    public NoteItem() {
        this.status = 0; // Default status is "New".
        this.createdAt = System.currentTimeMillis();
    }

    /**
     * Constructor to create a new note with all essential details.
     */
    public NoteItem(String id, String title, String content, String ownerId, String ownerName, String date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.status = 0; // Default status is "New".
        this.createdAt = System.currentTimeMillis();
        this.date = date;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getExecutorName() {
        return executorName;
    }

    public void setExecutorName(String executorName) {
        this.executorName = executorName;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public long getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(long reminderTime) {
        this.reminderTime = reminderTime;
    }

    public String getFamilyCode() {
        return familyCode;
    }

    public void setFamilyCode(String familyCode) {
        this.familyCode = familyCode;
    }
}
