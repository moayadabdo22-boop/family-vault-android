package com.familyvault.ui;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.family.data.db.DatabaseHelper;
import com.familyvault.R;
import com.familyvault.databinding.ActivityProfileBinding;
import com.familyvault.model.TaskItem;
import com.familyvault.model.User;
import com.familyvault.utils.Prefs;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    
    private ActivityProfileBinding binding;
    private Prefs prefs;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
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
        
        setupToolbar();
        displayUserInfo(currentUser);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.my_profile));
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void displayUserInfo(User user) {
        binding.tvFullName.setText(user.getFullName());
        binding.tvEmail.setText(user.getEmail());
        binding.tvRole.setText(user.getRole());
        
        // Display family code
        if (user.getFamilyCode() != null && !user.getFamilyCode().isEmpty()) {
            binding.tvFamilyCode.setText(user.getFamilyCode());
        } else {
            binding.tvFamilyCode.setText(getString(R.string.no_family_code));
        }
        
        // Calculate statistics
        int totalTasks = 0;
        int completedTasks = 0;
        List<TaskItem> allTasks = prefs.getTasks();
        
        for (TaskItem task : allTasks) {
            if (task.getOwnerId().equals(user.getId())) {
                totalTasks++;
                if (task.isCompleted()) {
                    completedTasks++;
                }
            }
        }
        
        binding.tvTotalTasks.setText(String.valueOf(totalTasks));
        binding.tvCompletedTasks.setText(String.valueOf(user.getCompletedTasks()));
        
        // Calculate completion rate
        if (totalTasks > 0) {
            int completionRate = (completedTasks * 100) / totalTasks;
            binding.tvCompletionRate.setText(String.format("%d%%", completionRate));
            binding.progressBar.setProgress(completionRate);
        } else {
            binding.tvCompletionRate.setText("0%");
            binding.progressBar.setProgress(0);
        }
        
        // Count passwords and notes
        int myPasswordsCount;
        int myNotesCount;
        
        myPasswordsCount = getMyPasswordsCount(user.getId());
            
        myNotesCount = (int) prefs.getNotes().stream()
            .filter(n -> n.getOwnerId().equals(user.getId()))
            .count();
        
        binding.tvPasswordsCount.setText(String.valueOf(myPasswordsCount));
        binding.tvNotesCount.setText(String.valueOf(myNotesCount));
    }

    private int getMyPasswordsCount(String userId) {
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_PASSWORDS,
            new String[]{DatabaseHelper.COLUMN_ID},
            DatabaseHelper.COLUMN_OWNER_ID + " = ?",
            new String[]{userId},
            null, null, null
        );
        int count = cursor.getCount();
        cursor.close();
        return count;
    }
}
