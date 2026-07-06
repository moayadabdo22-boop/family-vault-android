package com.familyvault.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

import com.example.family.data.db.DatabaseHelper;
import com.familyvault.R;
import com.familyvault.databinding.ActivityDashboardBinding;
import com.familyvault.model.User;
import com.familyvault.utils.Prefs;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * DashboardActivity serves as the main screen of the app after the user has logged in.
 * It displays welcome info, daily statistics, and navigation to main features.
 */
public class DashboardActivity extends AppCompatActivity {
    
    private ActivityDashboardBinding binding;
    private Prefs prefs;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefs = new Prefs(this);
        dbHelper = new DatabaseHelper(this);
        db = dbHelper.getReadableDatabase();
        
        User currentUser = prefs.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        
        setupUI(currentUser);
        setupClickListeners();
    }
    
    private void setupUI(User user) {
        binding.tvWelcome.setText(getString(R.string.welcome_user, user.getFullName()));
        binding.tvUserEmail.setText(user.getEmail());
        
        // Update statistics for the current user's family
        refreshStats(user);
    }

    private void refreshStats(User user) {
        String familyCode = user.getFamilyCode();
        String userId = user.getId();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // 1. Notes Count (Family-wide)
        int notesCount = getCount(DatabaseHelper.TABLE_NOTES, DatabaseHelper.COL_NOTE_FAMILY + "=?", new String[]{familyCode});
        binding.tvNotesCount.setText(String.valueOf(notesCount));

        // 2. Passwords Breakdown (My Account)
        int publicCount = getCount(DatabaseHelper.TABLE_PASSWORDS, 
                DatabaseHelper.COLUMN_OWNER_ID + "=? AND " + DatabaseHelper.COLUMN_IS_PRIVATE + "=?", 
                new String[]{userId, "0"});
        int privateCount = getCount(DatabaseHelper.TABLE_PASSWORDS, 
                DatabaseHelper.COLUMN_OWNER_ID + "=? AND " + DatabaseHelper.COLUMN_IS_PRIVATE + "=?", 
                new String[]{userId, "1"});
        binding.tvPublicCount.setText(String.valueOf(publicCount));
        binding.tvPrivateCount.setText(String.valueOf(privateCount));

        // 3. Today's Tasks Count (My Account)
        // Includes daily tasks and active recurring tasks
        int tasksCount = getTodayTasksCount(userId, today);
        binding.tvTasksCount.setText(String.valueOf(tasksCount));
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
        // Query tasks where (date == today) OR (isRecurring == 1 AND date <= today AND endDate >= today)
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
    
    private void setupClickListeners() {
        binding.cardNotes.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("fragment", "notes");
            startActivity(intent);
        });
        
        binding.cardPasswords.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("fragment", "passwords");
            startActivity(intent);
        });
        
        binding.cardTasks.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("fragment", "tasks");
            startActivity(intent);
        });
        
        binding.cardProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
        
        binding.cardMembers.setOnClickListener(v -> {
            startActivity(new Intent(this, MembersActivity.class));
        });
        
        binding.cardSummary.setOnClickListener(v -> {
            Intent intent = new Intent(this, SummaryActivity.class);
            intent.putExtra("user", prefs.getCurrentUser());
            startActivity(intent);
        });
        
        binding.btnLogout.setOnClickListener(v -> {
            prefs.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        User currentUser = prefs.getCurrentUser();
        if (currentUser != null) {
            refreshStats(currentUser);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
        if (dbHelper != null) dbHelper.close();
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }
}
