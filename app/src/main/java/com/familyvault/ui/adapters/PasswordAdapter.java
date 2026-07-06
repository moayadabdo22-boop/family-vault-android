package com.familyvault.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.familyvault.R;
import com.familyvault.databinding.ItemPasswordBinding;
import com.familyvault.model.PasswordItem;
import java.util.List;

/**
 * PasswordAdapter is a custom adapter for the RecyclerView in the PasswordsFragment.
 * Its job is to take a list of PasswordItem objects and create a view for each item
 * to be displayed in the list. It also handles user interactions with each item.
 */
public class PasswordAdapter extends RecyclerView.Adapter<PasswordAdapter.PasswordViewHolder> {

    // The list of password items to be displayed.
    private final List<PasswordItem> passwords;
    // An interface to communicate user actions (like edit or delete) back to the fragment.
    private final OnPasswordActionListener listener;
    // A simple array to keep track of the visibility state (masked or unmasked) for each password.
    private boolean[] isMasked;

    /**
     * An interface that the containing Fragment or Activity must implement.
     * This allows the adapter to send events back to its owner.
     */
    public interface OnPasswordActionListener {
        void onToggleVisibility(int position); // This is handled internally but kept for consistency.
        void onDelete(int position);
        void onEdit(int position);
    }

    /**
     * Constructor for the PasswordAdapter.
     * @param passwords The list of passwords to display.
     * @param listener The listener that will handle actions.
     */
    public PasswordAdapter(List<PasswordItem> passwords, OnPasswordActionListener listener) {
        this.passwords = passwords;
        this.listener = listener;
        // NOTE: This is a simple but potentially fragile way to manage state. A better approach
        // would be to have a boolean `isPasswordVisible` inside the PasswordItem model itself.
        this.isMasked = new boolean[1000];
        for (int i = 0; i < 1000; i++) isMasked[i] = true; // All passwords are masked by default.
    }

    /**
     * This method is called by the RecyclerView when it needs a new ViewHolder to represent an item.
     * It inflates the layout for a single password item.
     */
    @NonNull
    @Override
    public PasswordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item_password.xml layout using View Binding.
        ItemPasswordBinding binding = ItemPasswordBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new PasswordViewHolder(binding);
    }

    /**
     * This method is called by the RecyclerView to display the data at a specific position.
     * It gets the PasswordItem at the given position and tells the ViewHolder to bind to it.
     */
    @Override
    public void onBindViewHolder(@NonNull PasswordViewHolder holder, int position) {
        holder.bind(passwords.get(position), position);
    }

    /**
     * Returns the total number of items in the list.
     */
    @Override
    public int getItemCount() {
        return passwords.size();
    }

    /**
     * PasswordViewHolder holds the view for a single item in the RecyclerView.
     * It also sets up the click listeners for the buttons within that item view.
     */
    class PasswordViewHolder extends RecyclerView.ViewHolder {
        // The View Binding object for the item_password.xml layout.
        private final ItemPasswordBinding binding;

        public PasswordViewHolder(@NonNull ItemPasswordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Click listener for the show/hide password button.
            binding.btnToggleVisibility.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    isMasked[pos] = !isMasked[pos]; // Flip the masked state for this position.
                    notifyItemChanged(pos); // Refresh this item to show the change.
                }
            });

            // Click listener for the edit button.
            binding.btnEdit.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                // Pass the edit action to the fragment via the listener interface.
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onEdit(pos);
                }
            });

            // Click listener for the delete button.
            binding.btnDelete.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                // Pass the delete action to the fragment via the listener interface.
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onDelete(pos);
                }
            });
        }

        /**
         * Binds a PasswordItem object to the views in the ViewHolder.
         * @param item The PasswordItem data to display.
         * @param position The position of the item in the list.
         */
        public void bind(PasswordItem item, int position) {
            binding.tvTitle.setText(item.getTitle());
            binding.tvOwner.setText(itemView.getContext().getString(R.string.added_by, item.getOwnerName()));
            
            // Set the category text.
            binding.tvCategory.setText(item.getCategory());
            // Show a "Private" badge if the item is marked as private.
            if (item.isPrivate()) {
                binding.tvPrivateBadge.setVisibility(View.VISIBLE);
            } else {
                binding.tvPrivateBadge.setVisibility(View.GONE);
            }
            
            // Only show the username field if a username exists.
            if (item.getUsername() != null && !item.getUsername().isEmpty()) {
                binding.tvUsername.setText(item.getUsername());
                binding.tvUsername.setVisibility(View.VISIBLE);
            } else {
                binding.tvUsername.setVisibility(View.GONE);
            }

            // Handle the display of the password (masked or unmasked).
            if (isMasked[position]) {
                binding.tvPassword.setText("••••••••");
                binding.btnToggleVisibility.setImageResource(R.drawable.ic_visibility);
            } else {
                binding.tvPassword.setText(item.getPassword());
                binding.btnToggleVisibility.setImageResource(R.drawable.ic_visibility_off);
            }
        }
    }
}
