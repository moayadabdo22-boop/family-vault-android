package com.familyvault.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.familyvault.model.NoteItem;
import com.familyvault.model.PasswordItem;
import com.familyvault.model.TaskItem;
import com.familyvault.model.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Prefs is a helper class for managing SharedPreferences.
 * SharedPreferences is Android's way of storing small amounts of simple data (like settings or user info)
 * in a key-value format. This class centralizes all SharedPreferences operations.
 * It uses the Gson library to convert complex Java objects into JSON strings for storage.
 */
public class Prefs {
    // The name of the SharedPreferences file.
    private static final String PREF_NAME = "FamilyVaultPrefs";
    // Keys used to store and retrieve different pieces of data.
    private static final String KEY_CURRENT_USER = "current_user";
    private static final String KEY_ALL_USERS = "all_users";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_PASSWORDS = "passwords"; // Note: Passwords are now in the database, this key is legacy.
    private static final String KEY_NOTES = "notes";
    private static final String KEY_TASKS = "tasks";

    // The actual SharedPreferences object.
    private SharedPreferences sharedPreferences;
    // The Gson object used for converting objects to/from JSON.
    private Gson gson;

    /**
     * Constructor for the Prefs class.
     * @param context The application context, needed to get access to SharedPreferences.
     */
    public Prefs(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // --- User Management Methods ---

    /**
     * Saves the currently logged-in User object to SharedPreferences as a JSON string.
     * @param user The User object to save.
     */
    public void saveCurrentUser(User user) {
        String userJson = gson.toJson(user);
        sharedPreferences.edit().putString(KEY_CURRENT_USER, userJson).apply();
    }

    /**
     * Retrieves the currently logged-in User object from SharedPreferences.
     * @return The User object, or null if no user is saved.
     */
    public User getCurrentUser() {
        String userJson = sharedPreferences.getString(KEY_CURRENT_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }

    /**
     * Saves the entire list of all registered users to SharedPreferences.
     * @param users The list of User objects to save.
     */
    public void saveAllUsers(List<User> users) {
        String usersJson = gson.toJson(users);
        sharedPreferences.edit().putString(KEY_ALL_USERS, usersJson).apply();
    }

    /**
     * Retrieves the entire list of all registered users.
     * @return A List of User objects, or an empty list if none are found.
     */
    public List<User> getAllUsers() {
        String usersJson = sharedPreferences.getString(KEY_ALL_USERS, null);
        if (usersJson != null) {
            // We use TypeToken because Gson needs help to understand how to convert a JSON array back into a List of Users.
            Type type = new TypeToken<ArrayList<User>>() {}.getType();
            return gson.fromJson(usersJson, type);
        }
        return new ArrayList<>(); // Return an empty list to avoid null pointer errors.
    }

    /**
     * Adds a single new user to the existing list of all users and saves it.
     * @param user The new User to add.
     */
    public void addUser(User user) {
        List<User> users = getAllUsers();
        if (user.getId() == null) {
            user.setId(UUID.randomUUID().toString()); // Ensure the user has a unique ID.
        }
        users.add(user);
        saveAllUsers(users);
    }

    // --- Login State Methods ---

    /**
     * Saves the user's login state (true or false).
     * @param loggedIn The login status.
     */
    public void setLoggedIn(boolean loggedIn) {
        sharedPreferences.edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply();
    }

    /**
     * Checks if a user is currently logged in.
     * @return True if logged in, false otherwise.
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_LOGGED_IN, false);
    }

    // --- Note Data Methods ---

    /**
     * Saves the entire list of notes to SharedPreferences.
     * @param notes The list of NoteItem objects.
     */
    public void saveNotes(List<NoteItem> notes) {
        String notesJson = gson.toJson(notes);
        sharedPreferences.edit().putString(KEY_NOTES, notesJson).apply();
    }

    /**
     * A private helper method to get the raw, unfiltered list of all notes.
     * @return A list of all notes from all families.
     */
    private List<NoteItem> getAllNotesInternal() {
        String notesJson = sharedPreferences.getString(KEY_NOTES, null);
        if (notesJson != null) {
            Type type = new TypeToken<ArrayList<NoteItem>>() {}.getType();
            return gson.fromJson(notesJson, type);
        }
        return new ArrayList<>();
    }

    /**
     * Gets a filtered list of notes that are relevant to the current user's family.
     * @return A list of notes for the current user's family.
     */
    public List<NoteItem> getNotes() {
        User currentUser = getCurrentUser();
        if (currentUser == null) return new ArrayList<>();

        List<NoteItem> allItems = getAllNotesInternal();
        List<NoteItem> filteredItems = new ArrayList<>();
        
        for (NoteItem item : allItems) {
            // Notes are considered public within a family, so we just check if the family code matches.
            if (currentUser.getFamilyCode().equals(item.getFamilyCode())) {
                filteredItems.add(item);
            }
        }
        return filteredItems;
    }

    /**
     * Adds a single new note to the list and saves it.
     * @param note The new NoteItem to add.
     */
    public void addNote(NoteItem note) {
        List<NoteItem> notes = getAllNotesInternal();
        notes.add(note);
        saveNotes(notes);
    }

    /**
     * Finds an existing note by its ID and updates it with new data.
     * @param updatedNote The note with updated information.
     */
    public void updateNote(NoteItem updatedNote) {
        List<NoteItem> notes = getAllNotesInternal();
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(updatedNote.getId())) {
                notes.set(i, updatedNote);
                break;
            }
        }
        saveNotes(notes);
    }

    /**
     * Finds and deletes a note by its ID.
     * @param noteId The ID of the note to delete.
     */
    public void deleteNote(String noteId) {
        List<NoteItem> notes = getAllNotesInternal();
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(noteId)) {
                notes.remove(i);
                break;
            }
        }
        saveNotes(notes);
    }

    // --- Task Data Methods ---

    /**
     * Saves the entire list of tasks to SharedPreferences.
     * @param tasks The list of TaskItem objects.
     */
    public void saveTasks(List<TaskItem> tasks) {
        String tasksJson = gson.toJson(tasks);
        sharedPreferences.edit().putString(KEY_TASKS, tasksJson).apply();
    }

    /**
     * A private helper method to get the raw, unfiltered list of all tasks.
     * @return A list of all tasks from all families.
     */
    private List<TaskItem> getAllTasksInternal() {
        String tasksJson = sharedPreferences.getString(KEY_TASKS, null);
        if (tasksJson != null) {
            Type type = new TypeToken<ArrayList<TaskItem>>() {}.getType();
            return gson.fromJson(tasksJson, type);
        }
        return new ArrayList<>();
    }

    /**
     * Gets a filtered list of tasks that are relevant to the current user's family.
     * @return A list of tasks for the current user's family.
     */
    public List<TaskItem> getTasks() {
        User currentUser = getCurrentUser();
        if (currentUser == null) return new ArrayList<>();

        List<TaskItem> allItems = getAllTasksInternal();
        List<TaskItem> filteredItems = new ArrayList<>();

        for (TaskItem item : allItems) {
            // Tasks are considered public within a family, so we just check if the family code matches.
            if (currentUser.getFamilyCode().equals(item.getFamilyCode())) {
                filteredItems.add(item);
            }
        }
        return filteredItems;
    }

    /**
     * Adds a single new task to the list and saves it.
     * @param task The new TaskItem to add.
     */
    public void addTask(TaskItem task) {
        List<TaskItem> tasks = getAllTasksInternal();
        tasks.add(task);
        saveTasks(tasks);
    }

    /**
     * Finds an existing task by its ID and updates it with new data.
     * @param updatedTask The task with updated information.
     */
    public void updateTask(TaskItem updatedTask) {
        List<TaskItem> tasks = getAllTasksInternal();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(updatedTask.getId())) {
                tasks.set(i, updatedTask);
                break;
            }
        }
        saveTasks(tasks);
    }

    /**
     * Finds and deletes a task by its ID.
     * @param taskId The ID of the task to delete.
     */
    public void deleteTask(String taskId) {
        List<TaskItem> tasks = getAllTasksInternal();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(taskId)) {
                tasks.remove(i);
                break;
            }
        }
        saveTasks(tasks);
    }

    /**
     * Clears the current user's session data, effectively logging them out.
     */
    public void logout() {
        sharedPreferences.edit().remove(KEY_CURRENT_USER).remove(KEY_LOGGED_IN).apply();
    }
}
