package com.familyvault.ui;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.family.data.db.DatabaseHelper;
import com.familyvault.databinding.ActivityLoginBinding;
import com.familyvault.model.User;
import com.familyvault.utils.Prefs;

/**
 * LoginActivity handles user authentication using SQLite.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private Prefs prefs;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new Prefs(this);
        dbHelper = new DatabaseHelper(this);

        if (prefs.isLoggedIn()) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        initViews();
    }

    private void initViews() {
        binding.btnLogin.setOnClickListener(v -> login());
        binding.tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
        
        // Note: Forgot password would usually redirect to a new activity
        // binding.tvForgotPassword.setOnClickListener(v -> { ... });
    }

    private void login() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password is required");
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null, 
                DatabaseHelper.COL_USER_EMAIL + "=? AND " + DatabaseHelper.COL_USER_PASS + "=?",
                new String[]{email, password}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            User user = new User();
            user.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_EMAIL)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PASS)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ROLE)));
            user.setGender(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_GENDER)));
            user.setFamilyCode(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_FAMILY)));
            user.setCompletedTasks(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_COMPLETED)));
            user.setProfileImage(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_IMAGE)));

            prefs.saveCurrentUser(user);
            prefs.setLoggedIn(true);
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            cursor.close();
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            if (cursor != null) cursor.close();
        }
    }
}
