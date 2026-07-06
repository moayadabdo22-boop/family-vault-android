package com.familyvault.ui;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.family.data.db.DatabaseHelper;
import com.familyvault.R;
import com.familyvault.databinding.ActivityRegisterBinding;
import com.familyvault.model.User;
import com.familyvault.utils.Prefs;

import java.util.UUID;

/**
 * RegisterActivity handles new user registration.
 * Now persists users in the SQLite database for better data management.
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private Prefs prefs;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new Prefs(this);
        dbHelper = new DatabaseHelper(this);

        if (prefs.isLoggedIn()) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        initViews();
        setupRoleSpinner();
    }

    private void initViews() {
        binding.btnRegister.setOnClickListener(v -> register());
        binding.tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
        });
    }

    private void setupRoleSpinner() {
        String[] roles = getResources().getStringArray(R.array.roles_array);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        binding.spinnerRole.setAdapter(adapter);
    }

    private void register() {
        String fullName = binding.etFullName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();
        String role = binding.spinnerRole.getText().toString().trim();
        String familyCode = binding.etFamilyCode.getText().toString().trim();
        String gender = binding.rbMale.isChecked() ? "Male" : "Female";

        if (TextUtils.isEmpty(fullName)) {
            binding.tilFullName.setError("Full name is required");
            return;
        }
        
        // Email Validation for genuine domains
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Valid email is required");
            return;
        }
        
        if (!email.endsWith("@gmail.com") && !email.endsWith("@hotmail.com") && !email.endsWith("@outlook.com")) {
            binding.tilEmail.setError("Please use a genuine Gmail or Hotmail account");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // Check if email exists in DB
        android.database.Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null, DatabaseHelper.COL_USER_EMAIL + "=?", new String[]{email}, null, null, null);
        if (cursor != null && cursor.getCount() > 0) {
            binding.tilEmail.setError("Email already registered");
            cursor.close();
            return;
        }
        if (cursor != null) cursor.close();

        String finalFamilyCode = TextUtils.isEmpty(familyCode) ? UUID.randomUUID().toString().substring(0, 8).toUpperCase() : familyCode;

        User user = new User(UUID.randomUUID().toString(), fullName, email, password, role, gender);
        user.setFamilyCode(finalFamilyCode);

        // Save to Database
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_ID, user.getId());
        values.put(DatabaseHelper.COL_USER_NAME, user.getFullName());
        values.put(DatabaseHelper.COL_USER_EMAIL, user.getEmail());
        values.put(DatabaseHelper.COL_USER_PASS, user.getPassword());
        values.put(DatabaseHelper.COL_USER_ROLE, user.getRole());
        values.put(DatabaseHelper.COL_USER_GENDER, user.getGender());
        values.put(DatabaseHelper.COL_USER_FAMILY, user.getFamilyCode());
        values.put(DatabaseHelper.COL_USER_COMPLETED, 0);

        db.insert(DatabaseHelper.TABLE_USERS, null, values);

        prefs.saveCurrentUser(user);
        prefs.setLoggedIn(true);

        Toast.makeText(this, "Registration successful! Family Code: " + finalFamilyCode, Toast.LENGTH_LONG).show();
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
