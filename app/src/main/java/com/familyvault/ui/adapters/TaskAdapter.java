package com.familyvault.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.familyvault.databinding.ItemTaskBinding;
import com.familyvault.model.TaskItem;
import java.util.List;

/**
 * TaskAdapter is a custom adapter for the RecyclerView in the TasksFragment.
 * It takes a list of TaskItem objects and creates a view for each item.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    // The list of task items to be displayed.
    private final List<TaskItem> tasks;
    // An interface to communicate user actions (toggle complete, delete) back to the fragment.
    private final OnTaskActionListener listener;

    /**
     * An interface that the containing Fragment must implement to handle actions on a task item.
     */
    public interface OnTaskActionListener {
        void onToggleComplete(int position, boolean isCompleted);
        void onDelete(int position);
    }

    /**
     * Constructor for the TaskAdapter.
     * @param tasks The list of tasks to display.
     * @param listener The listener that will handle actions.
     */
    public TaskAdapter(List<TaskItem> tasks, OnTaskActionListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    /**
     * Called by the RecyclerView to create a new ViewHolder for a task item.
     * It inflates the layout for a single task item.
     */
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item_task.xml layout using View Binding.
        ItemTaskBinding binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }

    /**
     * Called by the RecyclerView to display the data at a specific position.
     * This method binds the task data to the views in the ViewHolder and sets up listeners.
     */
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskItem task = tasks.get(position);
        holder.binding.tvTaskTitle.setText(task.getTitle());
        
        // It's important to set the listener to null before changing the checked state programmatically.
        // This prevents the onCheckedChangeListener from being triggered accidentally.
        holder.binding.cbTask.setOnCheckedChangeListener(null);
        holder.binding.cbTask.setChecked(task.isCompleted());
        
        // Now, re-attach the listener to handle user interactions.
        holder.binding.cbTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onToggleComplete(holder.getAdapterPosition(), isChecked);
        });
        
        // Set the click listener for the delete button.
        holder.binding.btnDeleteTask.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(holder.getAdapterPosition());
        });
    }

    /**
     * Returns the total number of items in the list.
     */
    @Override
    public int getItemCount() {
        return tasks.size();
    }

    /**
     * TaskViewHolder holds the view for a single item in the RecyclerView.
     */
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        // The View Binding object for the item_task.xml layout.
        ItemTaskBinding binding;
        public TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
