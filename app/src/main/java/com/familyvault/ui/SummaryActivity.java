package com.familyvault.ui;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.family.data.db.DatabaseHelper;
import com.familyvault.databinding.ActivitySummaryBinding;
import com.familyvault.model.User;
import com.familyvault.utils.Prefs;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SummaryActivity extends AppCompatActivity {

    private ActivitySummaryBinding binding;
    private Prefs prefs;
    private User user;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySummaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new Prefs(this);
        dbHelper = new DatabaseHelper(this);
        db = dbHelper.getReadableDatabase();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            user = getIntent().getSerializableExtra("user", User.class);
        } else {
            user = (User) getIntent().getSerializableExtra("user");
        }

        if (user == null && savedInstanceState != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                user = savedInstanceState.getSerializable("user", User.class);
            } else {
                user = (User) savedInstanceState.getSerializable("user");
            }
        }

        if (user == null) {
            Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
            return;
        }

        initViews();
        displayUserDetails();
        updateStats();
        setupBackPressed();
    }

    private void updateStats() {
        String familyCode = user.getFamilyCode();
        String userId = user.getId();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Password counts
        int publicCount = getCount(DatabaseHelper.TABLE_PASSWORDS, 
                DatabaseHelper.COLUMN_FAMILY_CODE + "=? AND " + DatabaseHelper.COLUMN_IS_PRIVATE + "=?", 
                new String[]{familyCode, "0"});
        int privateCount = getCount(DatabaseHelper.TABLE_PASSWORDS, 
                DatabaseHelper.COLUMN_OWNER_ID + "=? AND " + DatabaseHelper.COLUMN_IS_PRIVATE + "=?", 
                new String[]{userId, "1"});
        
        binding.tvPasswordCount.setText(String.valueOf(publicCount + privateCount));
        binding.tvPublicPasswordsCount.setText(String.valueOf(publicCount));
        binding.tvPrivatePasswordsCount.setText(String.valueOf(privateCount));

        // Notes count
        int notesCount = getCount(DatabaseHelper.TABLE_NOTES, DatabaseHelper.COL_NOTE_FAMILY + "=?", new String[]{familyCode});
        binding.tvNoteCount.setText(String.valueOf(notesCount));

        // Today's Tasks count
        int tasksCount = getTodayTasksCount(userId, today);
        binding.tvTaskCount.setText(String.valueOf(tasksCount));
    }

    private int getCount(String table, String selection, String[] args) {
        Cursor cursor = db.query(table, new String[]{"COUNT(*)"}, selection, args, null, null, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private int getTodayTasksCount(String userId, String today) {
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_TASKS + 
                " WHERE " + DatabaseHelper.COL_TASK_OWNER_ID + "=? AND (" +
                DatabaseHelper.COL_TASK_DATE + "=? OR (" + 
                DatabaseHelper.COL_TASK_RECURRING + "=1 AND " + 
                DatabaseHelper.COL_TASK_DATE + "<=? AND " + 
                DatabaseHelper.COL_TASK_END_DATE + ">=?))";
        
        Cursor cursor = db.rawQuery(query, new String[]{userId, today, today, today});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private void setupBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateBackToRegister();
            }
        });
    }

    private void initViews() {
        binding.btnBack.setOnClickListener(v -> navigateBackToRegister());
        binding.btnConfirm.setOnClickListener(v -> confirmRegistration());
    }

    private void navigateBackToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        intent.putExtra("user", user);
        startActivity(intent);
        finish();
    }

    private void displayUserDetails() {
        binding.tvFullName.setText(user.getFullName());
        binding.tvEmail.setText(user.getEmail());
        binding.tvRole.setText(user.getRole());
        binding.tvGender.setText(user.getGender());
    }

    private void confirmRegistration() {
        // Persistence logic would go here if we were strictly using the DB for users
        prefs.addUser(user);
        prefs.saveCurrentUser(user);
        prefs.setLoggedIn(true);

        Toast.makeText(this, "Welcome to Family Vault!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
        if (dbHelper != null) dbHelper.close();
    }
}
