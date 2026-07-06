package com.familyvault.ui.fragments;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.family.data.db.DatabaseHelper;
import com.familyvault.R;
import com.familyvault.databinding.DialogAddPasswordBinding;
import com.familyvault.databinding.FragmentPasswordsBinding;
import com.familyvault.model.PasswordItem;
import com.familyvault.model.User;
import com.familyvault.ui.adapters.PasswordAdapter;
import com.familyvault.utils.NotificationHelper;
import com.familyvault.utils.Prefs;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * PasswordsFragment is responsible for displaying and managing the list of passwords for the user's family.
 * It handles adding, editing, deleting, and filtering passwords.
 */
public class PasswordsFragment extends Fragment {

    // View Binding object to easily access UI elements from the layout file.
    private FragmentPasswordsBinding binding;
    // Helper class for SharedPreferences, used here to get the current user's data.
    private Prefs prefs;
    // Adapter for the RecyclerView that displays the list of passwords.
    private PasswordAdapter adapter;
    // The complete list of all passwords for the current family, loaded from the database.
    private List<PasswordItem> allPasswords;
    // The list of passwords that are currently visible to the user after filtering.
    private List<PasswordItem> filteredPasswords;
    // Stores the currently active category filter (e.g., "Website", "Email").
    private String currentFilter = "All";

    // Helper class for creating and managing the app's SQLite database.
    private DatabaseHelper dbHelper;
    // The actual database object for performing read/write operations.
    private SQLiteDatabase db;

    /**
     * This method is called when the fragment's view is first created.
     * It inflates the layout and initializes the database helpers.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment using View Binding.
        binding = FragmentPasswordsBinding.inflate(inflater, container, false);
        // Initialize the database helper and get a writable database instance.
        dbHelper = new DatabaseHelper(requireActivity());
        db = dbHelper.getWritableDatabase();
        return binding.getRoot();
    }

    /**
     * This method is called after the fragment's view has been created.
     * It's where we set up the UI components and load the initial data.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize helper classes and lists.
        prefs = new Prefs(requireActivity());
        allPasswords = new ArrayList<>();
        filteredPasswords = new ArrayList<>();
        
        // Set up the UI components.
        setupCategoryFilter();
        initRecyclerView();
        // Load the initial list of passwords from the database.
        loadPasswords();
    }

    /**
     * This method is called when the fragment's view is being destroyed.
     * It's crucial to close the database connection here to prevent memory leaks.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (db != null) {
            db.close();
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    /**
     * Sets up the click listeners for all the category filter chips (e.g., All, Website, WiFi).
     */
    private void setupCategoryFilter() {
        binding.chipAll.setOnClickListener(v -> filterByCategory("All"));
        binding.chipWebsite.setOnClickListener(v -> filterByCategory("Website"));
        binding.chipWiFi.setOnClickListener(v -> filterByCategory("WiFi"));
        binding.chipSocial.setOnClickListener(v -> filterByCategory("Social Media Account"));
        binding.chipBank.setOnClickListener(v -> filterByCategory("Bank Account"));
        binding.chipEmail.setOnClickListener(v -> filterByCategory("Email"));
        binding.chipPrivate.setOnClickListener(v -> filterByCategory("Private"));
    }

    /**
     * Filters the `allPasswords` list based on the selected category and updates the UI.
     * @param category The category to filter by.
     */
    private void filterByCategory(String category) {
        currentFilter = category;
        
        // Update the visual state of the chips to show which one is selected.
        binding.chipAll.setChecked(category.equals("All"));
        binding.chipWebsite.setChecked(category.equals("Website"));
        binding.chipWiFi.setChecked(category.equals("WiFi"));
        binding.chipSocial.setChecked(category.equals("Social Media Account"));
        binding.chipBank.setChecked(category.equals("Bank Account"));
        binding.chipEmail.setChecked(category.equals("Email"));
        binding.chipPrivate.setChecked(category.equals("Private"));
        
        // Clear the currently displayed list.
        filteredPasswords.clear();
        User currentUser = prefs.getCurrentUser();
        
        // Loop through every password belonging to the family.
        for (PasswordItem item : allPasswords) {
            // Check if the current user has permission to view this item.
            // Public items are always viewable. Private items are only viewable by their owner.
            boolean canView = !item.isPrivate() || item.getOwnerId().equals(currentUser.getId());
            if (!canView) continue; // Skip to the next item if the user can't view this one.

            if (category.equals("All")) {
                filteredPasswords.add(item);
            } else if (category.equals("Private")) {
                // For the "Private" filter, only show items marked as private AND owned by the current user.
                if (item.isPrivate() && item.getOwnerId().equals(currentUser.getId())) {
                    filteredPasswords.add(item);
                }
            } else {
                // For all other categories, show public items that match the category.
                if (!item.isPrivate() && item.getCategory().equals(category)) {
                    filteredPasswords.add(item);
                }
            }
        }
        
        // Notify the adapter that the data has changed, so the RecyclerView updates.
        adapter.notifyDataSetChanged();
        // Show or hide the "empty list" message.
        updateEmptyView();
    }

    /**
     * Initializes the RecyclerView, its adapter, and the actions for each item (edit, delete).
     */
    private void initRecyclerView() {
        adapter = new PasswordAdapter(filteredPasswords, new PasswordAdapter.OnPasswordActionListener() {
            @Override
            public void onToggleVisibility(int position) {
                // This action is handled directly within the adapter class.
            }

            @Override
            public void onDelete(int position) {
                PasswordItem item = filteredPasswords.get(position);
                User currentUser = prefs.getCurrentUser();
                // A user can only delete passwords they own.
                if (item.getOwnerId().equals(currentUser.getId())) {
                    showDeleteConfirmation(item);
                } else {
                    Toast.makeText(requireActivity(), getString(R.string.only_owner_can_delete), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onEdit(int position) {
                PasswordItem item = filteredPasswords.get(position);
                User currentUser = prefs.getCurrentUser();
                // A user can only edit passwords they own.
                if (item.getOwnerId().equals(currentUser.getId())) {
                    showEditDialog(item);
                } else {
                    Toast.makeText(requireActivity(), getString(R.string.only_owner_can_edit), Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireActivity()));
        binding.recyclerView.setAdapter(adapter);
    }

    /**
     * Loads all passwords for the current user's family from the database into the `allPasswords` list.
     */
    private void loadPasswords() {
        allPasswords.clear();
        User currentUser = prefs.getCurrentUser();
        if (currentUser == null) return;

        // Query the database for all passwords matching the user's family code.
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_PASSWORDS, 
            null, 
            DatabaseHelper.COLUMN_FAMILY_CODE + " = ?", 
            new String[]{currentUser.getFamilyCode()},
            null, 
            null, 
            DatabaseHelper.COLUMN_CREATED_AT + " DESC" // Order by newest first.
        );

        // Loop through the database results and create PasswordItem objects.
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE));
                String username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
                String password = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PASSWORD));
                String ownerId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OWNER_ID));
                String ownerName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OWNER_NAME));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY));
                boolean isPrivate = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IS_PRIVATE)) == 1; // Convert 1/0 to true/false.

                PasswordItem item = new PasswordItem(id, title, username, password, ownerId, ownerName);
                item.setCategory(category);
                item.setPrivate(isPrivate);
                allPasswords.add(item);
            }
            cursor.close(); // Important: always close the cursor.
        }

        // Re-apply the current filter to the newly loaded data.
        filterByCategory(currentFilter);
    }

    /**
     * Checks if the filtered password list is empty and shows or hides the "No passwords found" message.
     */
    private void updateEmptyView() {
        if (filteredPasswords.isEmpty()) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.recyclerView.setVisibility(View.GONE);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.recyclerView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Displays the dialog for adding a new password.
     */
    public void showAddDialog() {
        // Inflate the dialog's layout using View Binding.
        DialogAddPasswordBinding dialogBinding = DialogAddPasswordBinding.inflate(getLayoutInflater());
        // Set up the category selection spinner.
        setupDialogSpinner(dialogBinding);

        // Create the AlertDialog.
        AlertDialog dialog = new AlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.add_new_item))
                .setView(dialogBinding.getRoot())
                .setPositiveButton(getString(R.string.confirm_button), null) // Set to null, we'll override it below.
                .setNegativeButton(getString(R.string.back_button), null)
                .create();

        // We override the positive button's click listener to prevent the dialog from closing on validation errors.
        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                // Get user input from the dialog fields.
                String title = dialogBinding.etTitle.getText().toString().trim();
                String username = dialogBinding.etUsername.getText().toString().trim();
                String password = dialogBinding.etPassword.getText().toString().trim();
                String category = dialogBinding.spinnerCategory.getText().toString();
                boolean isPrivate = dialogBinding.rbPrivate.isChecked();

                // --- Input Validation ---
                if (TextUtils.isEmpty(title)) {
                    dialogBinding.tilTitle.setError(getString(R.string.title_required));
                    return;
                }
                
                if (TextUtils.isEmpty(password)) {
                    dialogBinding.tilPassword.setError(getString(R.string.password_required));
                    return;
                }
                
                User currentUser = prefs.getCurrentUser();
                
                // Use ContentValues to package the data for database insertion.
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_ID, UUID.randomUUID().toString()); // Generate a unique ID.
                values.put(DatabaseHelper.COLUMN_TITLE, title);
                values.put(DatabaseHelper.COLUMN_USERNAME, username);
                values.put(DatabaseHelper.COLUMN_PASSWORD, password);
                values.put(DatabaseHelper.COLUMN_OWNER_ID, currentUser.getId());
                values.put(DatabaseHelper.COLUMN_OWNER_NAME, currentUser.getFullName());
                values.put(DatabaseHelper.COLUMN_CATEGORY, category);
                values.put(DatabaseHelper.COLUMN_IS_PRIVATE, isPrivate ? 1 : 0); // Store boolean as 1 or 0.
                values.put(DatabaseHelper.COLUMN_FAMILY_CODE, currentUser.getFamilyCode());
                values.put(DatabaseHelper.COLUMN_CREATED_AT, System.currentTimeMillis());

                // Insert the new row into the database.
                long newRowId = db.insert(DatabaseHelper.TABLE_PASSWORDS, null, values);

                // Check if the insertion was successful.
                if (newRowId != -1) {
                    loadPasswords(); // Reload the password list to show the new item.
                    NotificationHelper.showNotification(
                        requireContext(),
                        getString(R.string.app_name),
                        currentUser.getFullName() + " " + getString(R.string.added_new_password)
                    );
                    dialog.dismiss(); // Close the dialog.
                } else {
                    Toast.makeText(requireActivity(), "Error saving password", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    /**
     * Displays the dialog for editing an existing password.
     * @param item The PasswordItem to be edited.
     */
    private void showEditDialog(PasswordItem item) {
        DialogAddPasswordBinding dialogBinding = DialogAddPasswordBinding.inflate(getLayoutInflater());
        setupDialogSpinner(dialogBinding);
        
        // Pre-fill the dialog with the existing data.
        dialogBinding.etTitle.setText(item.getTitle());
        dialogBinding.etUsername.setText(item.getUsername());
        dialogBinding.etPassword.setText(item.getPassword());
        dialogBinding.spinnerCategory.setText(item.getCategory(), false);
        
        if (item.isPrivate()) {
            dialogBinding.rbPrivate.setChecked(true);
        } else {
            dialogBinding.rbPublic.setChecked(true);
        }

        AlertDialog dialog = new AlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.edit_password))
                .setView(dialogBinding.getRoot())
                .setPositiveButton(getString(R.string.save), null)
                .setNegativeButton(getString(R.string.back_button), null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                // Get the updated values from the dialog.
                String title = dialogBinding.etTitle.getText().toString().trim();
                String username = dialogBinding.etUsername.getText().toString().trim();
                String password = dialogBinding.etPassword.getText().toString().trim();
                String category = dialogBinding.spinnerCategory.getText().toString();
                boolean isPrivate = dialogBinding.rbPrivate.isChecked();

                if (TextUtils.isEmpty(title)) {
                    dialogBinding.tilTitle.setError(getString(R.string.title_required));
                    return;
                }
                
                if (TextUtils.isEmpty(password)) {
                    dialogBinding.tilPassword.setError(getString(R.string.password_required));
                    return;
                }
                
                // Package the new values.
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_TITLE, title);
                values.put(DatabaseHelper.COLUMN_USERNAME, username);
                values.put(DatabaseHelper.COLUMN_PASSWORD, password);
                values.put(DatabaseHelper.COLUMN_CATEGORY, category);
                values.put(DatabaseHelper.COLUMN_IS_PRIVATE, isPrivate ? 1 : 0);

                // Update the row in the database where the ID matches.
                int rowsAffected = db.update(DatabaseHelper.TABLE_PASSWORDS, values, DatabaseHelper.COLUMN_ID + " = ?", new String[]{item.getId()});
                
                if (rowsAffected > 0) {
                    loadPasswords(); // Reload the list to show the changes.
                    dialog.dismiss();
                } else {
                     Toast.makeText(requireActivity(), "Error updating password", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    /**
     * Sets up the adapter for the category selection spinner in the add/edit dialog.
     */
    private void setupDialogSpinner(DialogAddPasswordBinding dialogBinding) {
        String[] categories = getResources().getStringArray(R.array.password_categories);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                requireActivity(),
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        dialogBinding.spinnerCategory.setAdapter(categoryAdapter);
    }

    /**
     * Shows a confirmation dialog before deleting a password.
     * @param item The PasswordItem to be deleted.
     */
    private void showDeleteConfirmation(PasswordItem item) {
        new AlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.delete))
                .setMessage(getString(R.string.confirm_delete_password))
                .setPositiveButton(getString(R.string.delete), (dialog, which) -> {
                    // Delete the row from the database where the ID matches.
                    int rowsAffected = db.delete(DatabaseHelper.TABLE_PASSWORDS, DatabaseHelper.COLUMN_ID + " = ?", new String[]{item.getId()});
                    if (rowsAffected > 0) {
                        loadPasswords(); // Reload the list.
                    } else {
                        Toast.makeText(requireActivity(), "Error deleting password", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(getString(R.string.back_button), null)
                .show();
    }
}
