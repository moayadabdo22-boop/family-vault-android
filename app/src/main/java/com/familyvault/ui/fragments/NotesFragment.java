package com.familyvault.ui.fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.family.data.db.DatabaseHelper;
import com.familyvault.R;
import com.familyvault.databinding.DialogAddNoteBinding;
import com.familyvault.databinding.FragmentNotesBinding;
import com.familyvault.model.NoteItem;
import com.familyvault.model.User;
import com.familyvault.ui.adapters.NoteAdapter;
import com.familyvault.utils.NotificationHelper;
import com.familyvault.utils.Prefs;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * NotesFragment is responsible for displaying and managing the list of notes for the user's family.
 * Data is now persisted in the SQLite database.
 */
public class NotesFragment extends Fragment {

    private FragmentNotesBinding binding;
    private Prefs prefs;
    private NoteAdapter adapter;
    private List<NoteItem> filteredNotes;
    private String selectedDate;
    private long selectedReminderTime = 0;
    
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNotesBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        db = dbHelper.getWritableDatabase();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefs = new Prefs(requireActivity());
        filteredNotes = new ArrayList<>();
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(new Date());
        
        setupDateNavigation();
        initRecyclerView();
        loadNotes();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (db != null) db.close();
        if (dbHelper != null) dbHelper.close();
    }

    private void setupDateNavigation() {
        updateDateDisplay();
        
        binding.btnPreviousDay.setOnClickListener(v -> {
            changeDate(-1);
        });
        
        binding.btnNextDay.setOnClickListener(v -> {
            changeDate(1);
        });
        
        binding.btnToday.setOnClickListener(v -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            selectedDate = sdf.format(new Date());
            updateDateDisplay();
            loadNotes();
        });
        
        binding.tvCurrentDate.setOnClickListener(v -> showDatePicker());
    }

    private void changeDate(int days) {
        Calendar cal = Calendar.getInstance();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            cal.setTime(sdf.parse(selectedDate));
            cal.add(Calendar.DAY_OF_MONTH, days);
            selectedDate = sdf.format(cal.getTime());
            updateDateDisplay();
            loadNotes();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateDateDisplay() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(selectedDate);
            SimpleDateFormat displayFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault());
            binding.tvCurrentDate.setText(displayFormat.format(date));
        } catch (Exception e) {
            binding.tvCurrentDate.setText(selectedDate);
        }
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            cal.setTime(sdf.parse(selectedDate));
        } catch (Exception e) { e.printStackTrace(); }
        
        DatePickerDialog dialog = new DatePickerDialog(
            requireContext(),
            (view, year, month, dayOfMonth) -> {
                Calendar selected = Calendar.getInstance();
                selected.set(year, month, dayOfMonth);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDate = sdf.format(selected.getTime());
                updateDateDisplay();
                loadNotes();
            },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void initRecyclerView() {
        adapter = new NoteAdapter(filteredNotes, new NoteAdapter.OnNoteActionListener() {
            @Override
            public void onEdit(int position) {
                NoteItem note = filteredNotes.get(position);
                User currentUser = prefs.getCurrentUser();
                if (note.getOwnerId().equals(currentUser.getId())) {
                    showEditDialog(note);
                } else {
                    Toast.makeText(requireActivity(), "Only the owner can edit this", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onDelete(int position) {
                NoteItem note = filteredNotes.get(position);
                User currentUser = prefs.getCurrentUser();
                if (note.getOwnerId().equals(currentUser.getId())) {
                    showDeleteConfirmation(note);
                } else {
                    Toast.makeText(requireActivity(), "Only the owner can delete this", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onToggleComplete(int position, boolean isCompleted) {
                NoteItem note = filteredNotes.get(position);
                User currentUser = prefs.getCurrentUser();
                
                int newStatus;
                if (note.getStatus() == 0) {
                    newStatus = 1;
                    note.setExecutorName(currentUser.getFullName());
                    NotificationHelper.showNotification(requireContext(), getString(R.string.app_name), 
                        String.format(getString(R.string.notif_task_update), currentUser.getFullName()));
                } else if (note.getStatus() == 1) {
                    newStatus = 2;
                } else {
                    newStatus = 0;
                    note.setExecutorName(null);
                }
                
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_NOTE_STATUS, newStatus);
                values.put(DatabaseHelper.COL_NOTE_EXECUTOR, note.getExecutorName());
                db.update(DatabaseHelper.TABLE_NOTES, values, DatabaseHelper.COL_NOTE_ID + "=?", new String[]{note.getId()});
                loadNotes();
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireActivity()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadNotes() {
        filteredNotes.clear();
        User currentUser = prefs.getCurrentUser();
        if (currentUser == null) return;

        Cursor cursor = db.query(DatabaseHelper.TABLE_NOTES, null, 
                DatabaseHelper.COL_NOTE_DATE + "=? AND " + DatabaseHelper.COL_NOTE_FAMILY + "=?",
                new String[]{selectedDate, currentUser.getFamilyCode()}, null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                NoteItem item = new NoteItem();
                item.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_ID)));
                item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_TITLE)));
                item.setContent(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_CONTENT)));
                item.setOwnerId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_OWNER_ID)));
                item.setOwnerName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_OWNER_NAME)));
                item.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_STATUS)));
                item.setExecutorName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_EXECUTOR)));
                item.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_DATE)));
                item.setReminderTime(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_REMINDER)));
                item.setFamilyCode(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_FAMILY)));
                filteredNotes.add(item);
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        updateEmptyView();
    }

    private void updateEmptyView() {
        binding.tvEmpty.setVisibility(filteredNotes.isEmpty() ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(filteredNotes.isEmpty() ? View.GONE : View.VISIBLE);
    }

    public void showAddDialog() {
        DialogAddNoteBinding dialogBinding = DialogAddNoteBinding.inflate(getLayoutInflater());
        selectedReminderTime = 0;

        dialogBinding.btnSetReminder.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(requireContext(), (view, hour, minute) -> {
                Calendar reminder = Calendar.getInstance();
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    reminder.setTime(sdf.parse(selectedDate));
                    reminder.set(Calendar.HOUR_OF_DAY, hour);
                    reminder.set(Calendar.MINUTE, minute);
                    selectedReminderTime = reminder.getTimeInMillis();
                    dialogBinding.tvReminderTime.setText("Reminder: " + String.format(Locale.getDefault(), "%02d:%02d", hour, minute));
                    dialogBinding.tvReminderTime.setVisibility(View.VISIBLE);
                } catch (Exception e) { e.printStackTrace(); }
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        new AlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.add_new_item))
                .setView(dialogBinding.getRoot())
                .setPositiveButton(getString(R.string.confirm_button), (d, w) -> {
                    String title = dialogBinding.etTitle.getText().toString().trim();
                    String content = dialogBinding.etContent.getText().toString().trim();
                    if (!TextUtils.isEmpty(title)) {
                        saveNoteToDb(title, content);
                    }
                })
                .setNegativeButton(getString(R.string.back_button), null)
                .show();
    }

    private void saveNoteToDb(String title, String content) {
        User currentUser = prefs.getCurrentUser();
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.COL_NOTE_ID, UUID.randomUUID().toString());
        v.put(DatabaseHelper.COL_NOTE_TITLE, title);
        v.put(DatabaseHelper.COL_NOTE_CONTENT, content);
        v.put(DatabaseHelper.COL_NOTE_OWNER_ID, currentUser.getId());
        v.put(DatabaseHelper.COL_NOTE_OWNER_NAME, currentUser.getFullName());
        v.put(DatabaseHelper.COL_NOTE_STATUS, 0);
        v.put(DatabaseHelper.COL_NOTE_DATE, selectedDate);
        v.put(DatabaseHelper.COL_NOTE_REMINDER, selectedReminderTime);
        v.put(DatabaseHelper.COL_NOTE_FAMILY, currentUser.getFamilyCode());

        db.insert(DatabaseHelper.TABLE_NOTES, null, v);
        loadNotes();
        NotificationHelper.sendNoteAddedNotification(requireContext(), currentUser.getFullName(), title);
    }

    private void showEditDialog(NoteItem note) {
        DialogAddNoteBinding dialogBinding = DialogAddNoteBinding.inflate(getLayoutInflater());
        dialogBinding.etTitle.setText(note.getTitle());
        dialogBinding.etContent.setText(note.getContent());
        
        new AlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.edit))
                .setView(dialogBinding.getRoot())
                .setPositiveButton(getString(R.string.confirm_button), (d, w) -> {
                    ContentValues v = new ContentValues();
                    v.put(DatabaseHelper.COL_NOTE_TITLE, dialogBinding.etTitle.getText().toString().trim());
                    v.put(DatabaseHelper.COL_NOTE_CONTENT, dialogBinding.etContent.getText().toString().trim());
                    db.update(DatabaseHelper.TABLE_NOTES, v, DatabaseHelper.COL_NOTE_ID + "=?", new String[]{note.getId()});
                    loadNotes();
                })
                .setNegativeButton(getString(R.string.back_button), null)
                .show();
    }

    private void showDeleteConfirmation(NoteItem note) {
        new AlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.delete))
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton(getString(R.string.delete), (d, w) -> {
                    db.delete(DatabaseHelper.TABLE_NOTES, DatabaseHelper.COL_NOTE_ID + "=?", new String[]{note.getId()});
                    loadNotes();
                })
                .setNegativeButton(getString(R.string.back_button), null)
                .show();
    }
}
