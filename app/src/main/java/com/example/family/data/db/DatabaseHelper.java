package com.example.family.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper is a class that simplifies the creation and version management of the app's SQLite database.
 * It now handles Users, Passwords, Notes, and Tasks for better persistence.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "family_vault_db";
    private static final int DATABASE_VERSION = 3; // Incremented for new tables

    // --- Users Table ---
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "fullName";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASS = "password";
    public static final String COL_USER_ROLE = "role";
    public static final String COL_USER_GENDER = "gender";
    public static final String COL_USER_FAMILY = "familyCode";
    public static final String COL_USER_COMPLETED = "completedTasks";
    public static final String COL_USER_IMAGE = "profileImage"; // For profile picture

    // --- Passwords Table ---
    public static final String TABLE_PASSWORDS = "passwords";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_OWNER_ID = "ownerId";
    public static final String COLUMN_OWNER_NAME = "ownerName";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_IS_PRIVATE = "isPrivate";
    public static final String COLUMN_CREATED_AT = "createdAt";
    public static final String COLUMN_FAMILY_CODE = "familyCode";

    // --- Notes Table ---
    public static final String TABLE_NOTES = "notes";
    public static final String COL_NOTE_ID = "id";
    public static final String COL_NOTE_TITLE = "title";
    public static final String COL_NOTE_CONTENT = "content";
    public static final String COL_NOTE_OWNER_ID = "ownerId";
    public static final String COL_NOTE_OWNER_NAME = "ownerName";
    public static final String COL_NOTE_STATUS = "status";
    public static final String COL_NOTE_EXECUTOR = "executorName";
    public static final String COL_NOTE_DATE = "date";
    public static final String COL_NOTE_REMINDER = "reminderTime";
    public static final String COL_NOTE_FAMILY = "familyCode";

    // --- Tasks Table ---
    public static final String TABLE_TASKS = "tasks";
    public static final String COL_TASK_ID = "id";
    public static final String COL_TASK_TITLE = "title";
    public static final String COL_TASK_OWNER_ID = "ownerId";
    public static final String COL_TASK_OWNER_NAME = "ownerName";
    public static final String COL_TASK_COMPLETED = "isCompleted";
    public static final String COL_TASK_DATE = "date";
    public static final String COL_TASK_END_DATE = "endDate";
    public static final String COL_TASK_RECURRING = "isRecurring";
    public static final String COL_TASK_REMINDER = "reminderTime";
    public static final String COL_TASK_FAMILY = "familyCode";

    // SQL Create Statements
    private static final String CREATE_USERS = "CREATE TABLE " + TABLE_USERS + " (" +
            COL_USER_ID + " TEXT PRIMARY KEY, " + COL_USER_NAME + " TEXT, " +
            COL_USER_EMAIL + " TEXT UNIQUE, " + COL_USER_PASS + " TEXT, " +
            COL_USER_ROLE + " TEXT, " + COL_USER_GENDER + " TEXT, " +
            COL_USER_FAMILY + " TEXT, " + COL_USER_COMPLETED + " INTEGER, " +
            COL_USER_IMAGE + " TEXT);";

    private static final String CREATE_PASSWORDS = "CREATE TABLE " + TABLE_PASSWORDS + " (" +
            COLUMN_ID + " TEXT PRIMARY KEY, " + COLUMN_TITLE + " TEXT, " +
            COLUMN_USERNAME + " TEXT, " + COLUMN_PASSWORD + " TEXT, " +
            COLUMN_OWNER_ID + " TEXT, " + COLUMN_OWNER_NAME + " TEXT, " +
            COLUMN_CATEGORY + " TEXT, " + COLUMN_IS_PRIVATE + " INTEGER, " +
            COLUMN_FAMILY_CODE + " TEXT, " + COLUMN_CREATED_AT + " INTEGER);";

    private static final String CREATE_NOTES = "CREATE TABLE " + TABLE_NOTES + " (" +
            COL_NOTE_ID + " TEXT PRIMARY KEY, " + COL_NOTE_TITLE + " TEXT, " +
            COL_NOTE_CONTENT + " TEXT, " + COL_NOTE_OWNER_ID + " TEXT, " +
            COL_NOTE_OWNER_NAME + " TEXT, " + COL_NOTE_STATUS + " INTEGER, " +
            COL_NOTE_EXECUTOR + " TEXT, " + COL_NOTE_DATE + " TEXT, " +
            COL_NOTE_REMINDER + " INTEGER, " + COL_NOTE_FAMILY + " TEXT);";

    private static final String CREATE_TASKS = "CREATE TABLE " + TABLE_TASKS + " (" +
            COL_TASK_ID + " TEXT PRIMARY KEY, " + COL_TASK_TITLE + " TEXT, " +
            COL_TASK_OWNER_ID + " TEXT, " + COL_TASK_OWNER_NAME + " TEXT, " +
            COL_TASK_COMPLETED + " INTEGER, " + COL_TASK_DATE + " TEXT, " +
            COL_TASK_END_DATE + " TEXT, " + COL_TASK_RECURRING + " INTEGER, " +
            COL_TASK_REMINDER + " INTEGER, " + COL_TASK_FAMILY + " TEXT);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_PASSWORDS);
        db.execSQL(CREATE_NOTES);
        db.execSQL(CREATE_TASKS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PASSWORDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }
}
