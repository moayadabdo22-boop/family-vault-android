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
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.familyvault.R;
import com.example.family.data.db.DatabaseHelper;
import com.familyvault.databinding.FragmentTasksBinding;
import com.familyvault.model.TaskItem;
import com.familyvault.model.User;
import com.familyvault.ui.adapters.TaskAdapter;
import com.familyvault.utils.NotificationHelper;
import com.familyvault.utils.Prefs;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class TasksFragment extends Fragment {
    private FragmentTasksBinding binding;
    private Prefs prefs;
    private TaskAdapter adapter;
    private List<TaskItem> myTasks;
    private String selectedDate;
    private long selectedReminderTime = 0;
    private String selectedEndDate = "";
    
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTasksBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        db = dbHelper.getWritableDatabase();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefs = new Prefs(requireContext());
        myTasks = new ArrayList<>();
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(new Date());
        
        setupRecyclerView();
        setupDateNavigation();
        loadTasks();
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
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            updateDateDisplay();
            loadTasks();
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
            loadTasks();
        } catch (Exception e) { e.printStackTrace(); }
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
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selected.getTime());
            updateDateDisplay();
            loadTasks();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(myTasks, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onToggleComplete(int position, boolean isCompleted) {
                TaskItem task = myTasks.get(position);
                updateTaskCompletion(task, isCompleted);
            }

            @Override
            public void onDelete(int position) {
                TaskItem task = myTasks.get(position);
                deleteTask(task.getId());
            }
        });
        binding.rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTasks.setAdapter(adapter);
    }

    private void updateTaskCompletion(TaskItem task, boolean isCompleted) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_TASK_COMPLETED, isCompleted ? 1 : 0);
        db.update(DatabaseHelper.TABLE_TASKS, values, DatabaseHelper.COL_TASK_ID + "=?", new String[]{task.getId()});
        loadTasks();
    }

    private void deleteTask(String taskId) {
        db.delete(DatabaseHelper.TABLE_TASKS, DatabaseHelper.COL_TASK_ID + "=?", new String[]{taskId});
        loadTasks();
    }

    public void loadTasks() {
        User currentUser = prefs.getCurrentUser();
        if (currentUser == null) return;
        
        myTasks.clear();
        // Query tasks for today: (date == selectedDate) OR (isRecurring == 1 AND date <= selectedDate AND endDate >= selectedDate)
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_TASKS + 
                " WHERE " + DatabaseHelper.COL_TASK_OWNER_ID + "=? AND (" +
                DatabaseHelper.COL_TASK_DATE + "=? OR (" + 
                DatabaseHelper.COL_TASK_RECURRING + "=1 AND " + 
                DatabaseHelper.COL_TASK_DATE + "<=? AND " + 
                DatabaseHelper.COL_TASK_END_DATE + ">=?))";
        
        Cursor cursor = db.rawQuery(query, new String[]{currentUser.getId(), selectedDate, selectedDate, selectedDate});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                TaskItem item = new TaskItem();
                item.setId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ID)));
                item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_TITLE)));
                item.setOwnerId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_OWNER_ID)));
                item.setOwnerName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_OWNER_NAME)));
                item.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_COMPLETED)) == 1);
                item.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_DATE)));
                item.setEndDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_END_DATE)));
                item.setRecurring(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_RECURRING)) == 1);
                item.setReminderTime(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_REMINDER)));
                myTasks.add(item);
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        updateEmptyView();
    }

    private void updateEmptyView() {
        binding.tvNoTasks.setVisibility(myTasks.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvTasks.setVisibility(myTasks.isEmpty() ? View.GONE : View.VISIBLE);
    }

    public void showAddDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_task, null);
        EditText etTask = dialogView.findViewById(R.id.etTaskTitle);
        SwitchMaterial switchRecurring = dialogView.findViewById(R.id.switchRecurring);
        Button btnSetEndDate = dialogView.findViewById(R.id.btnSetEndDate);
        TextView tvEndDate = dialogView.findViewById(R.id.tvEndDate);
        Button btnSetReminder = dialogView.findViewById(R.id.btnSetReminder);
        TextView tvReminderTime = dialogView.findViewById(R.id.tvReminderTime);
        
        selectedReminderTime = 0;
        selectedEndDate = selectedDate; 

        switchRecurring.setOnCheckedChangeListener((v, isChecked) -> {
            btnSetEndDate.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            tvEndDate.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        btnSetEndDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (view, year, month, day) -> {
                Calendar end = Calendar.getInstance();
                selectedEndDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, day);
                tvEndDate.setText("End Date: " + selectedEndDate);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSetReminder.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(requireContext(), (view, hour, minute) -> {
                Calendar reminder = Calendar.getInstance();
                reminder.set(Calendar.HOUR_OF_DAY, hour);
                reminder.set(Calendar.MINUTE, minute);
                selectedReminderTime = reminder.getTimeInMillis();
                tvReminderTime.setText("Reminder: " + String.format(Locale.getDefault(), "%02d:%02d", hour, minute));
                tvReminderTime.setVisibility(View.VISIBLE);
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Task")
                .setView(dialogView)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    String title = etTask.getText().toString().trim();
                    if (!TextUtils.isEmpty(title)) {
                        saveTaskToDb(title, switchRecurring.isChecked());
                    }
                })
                .setNegativeButton("Back", null)
                .show();
    }

    private void saveTaskToDb(String title, boolean isRecurring) {
        User currentUser = prefs.getCurrentUser();
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.COL_TASK_ID, UUID.randomUUID().toString());
        v.put(DatabaseHelper.COL_TASK_TITLE, title);
        v.put(DatabaseHelper.COL_TASK_OWNER_ID, currentUser.getId());
        v.put(DatabaseHelper.COL_TASK_OWNER_NAME, currentUser.getFullName());
        v.put(DatabaseHelper.COL_TASK_COMPLETED, 0);
        v.put(DatabaseHelper.COL_TASK_DATE, selectedDate);
        v.put(DatabaseHelper.COL_TASK_END_DATE, isRecurring ? selectedEndDate : selectedDate);
        v.put(DatabaseHelper.COL_TASK_RECURRING, isRecurring ? 1 : 0);
        v.put(DatabaseHelper.COL_TASK_REMINDER, selectedReminderTime);
        v.put(DatabaseHelper.COL_TASK_FAMILY, currentUser.getFamilyCode());

        db.insert(DatabaseHelper.TABLE_TASKS, null, v);
        loadTasks();
        NotificationHelper.sendTaskAddedNotification(requireContext(), currentUser.getFullName(), title);
    }
}
