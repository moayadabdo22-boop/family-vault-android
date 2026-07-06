package com.familyvault.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.familyvault.R;
import com.familyvault.databinding.ItemNoteBinding;
import com.familyvault.model.NoteItem;
import java.util.List;

/**
 * NoteAdapter is a custom adapter for the RecyclerView in the NotesFragment.
 * It takes a list of NoteItem objects and creates a view for each item, handling user interactions.
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    // The list of note items to be displayed.
    private final List<NoteItem> notes;
    // An interface to communicate user actions (edit, delete, toggle status) back to the fragment.
    private final OnNoteActionListener listener;

    /**
     * An interface that the containing Fragment must implement to handle actions on a note item.
     */
    public interface OnNoteActionListener {
        void onEdit(int position);
        void onDelete(int position);
        void onToggleComplete(int position, boolean isCompleted);
    }

    /**
     * Constructor for the NoteAdapter.
     * @param notes The list of notes to display.
     * @param listener The listener that will handle actions.
     */
    public NoteAdapter(List<NoteItem> notes, OnNoteActionListener listener) {
        this.notes = notes;
        this.listener = listener;
    }

    /**
     * Called by the RecyclerView to create a new ViewHolder for a note item.
     * It inflates the layout for a single note item.
     */
    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item_note.xml layout using View Binding.
        ItemNoteBinding binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new NoteViewHolder(binding);
    }

    /**
     * Called by the RecyclerView to display the data at a specific position.
     * It gets the NoteItem at the given position and tells the ViewHolder to bind to it.
     */
    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(notes.get(position));
    }

    /**
     * Returns the total number of items in the list.
     */
    @Override
    public int getItemCount() {
        return notes.size();
    }

    /**
     * NoteViewHolder holds the view for a single item in the RecyclerView.
     * It also sets up click listeners for the buttons and the item itself.
     */
    class NoteViewHolder extends RecyclerView.ViewHolder {
        // The View Binding object for the item_note.xml layout.
        private final ItemNoteBinding binding;

        public NoteViewHolder(@NonNull ItemNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Click listener for the edit button.
            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(getAdapterPosition());
            });

            // Click listener for the delete button.
            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(getAdapterPosition());
            });
            
            // Click listener for the entire item view, used to toggle the note's status.
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onToggleComplete(getAdapterPosition(), true);
            });
        }

        /**
         * Binds a NoteItem object to the views in the ViewHolder.
         * @param item The NoteItem data to display.
         */
        public void bind(NoteItem item) {
            binding.tvTitle.setText(item.getTitle());
            binding.tvContent.setText(item.getContent());
            binding.tvOwner.setText(String.format(itemView.getContext().getString(R.string.added_by), item.getOwnerName()));
            
            // Get colors for styling the status indicators.
            int colorPrimary = ContextCompat.getColor(itemView.getContext(), R.color.primary);
            int colorGray = ContextCompat.getColor(itemView.getContext(), R.color.gray_400);
            
            // --- Logic to update the visual status of the note ---

            // Status 1: In Progress
            if (item.getStatus() >= 1) {
                // If status is 1 or more, color the "In Progress" indicator.
                binding.ivStatus1.setColorFilter(colorPrimary);
                binding.tvStatus1.setTextColor(colorPrimary);
                binding.tvExecutor.setVisibility(View.VISIBLE);
                binding.tvExecutor.setText(String.format(itemView.getContext().getString(R.string.executing_by), item.getExecutorName()));
            } else {
                // Otherwise, keep it gray.
                binding.ivStatus1.setColorFilter(colorGray);
                binding.tvStatus1.setTextColor(colorGray);
                binding.tvExecutor.setVisibility(View.GONE);
            }
            
            // Status 2: Completed
            if (item.getStatus() >= 2) {
                // If status is 2, color the "Completed" indicator.
                binding.ivStatus2.setColorFilter(colorPrimary);
                binding.tvStatus2.setTextColor(colorPrimary);
            } else {
                // Otherwise, keep it gray.
                binding.ivStatus2.setColorFilter(colorGray);
                binding.tvStatus2.setTextColor(colorGray);
            }
        }
    }
}
