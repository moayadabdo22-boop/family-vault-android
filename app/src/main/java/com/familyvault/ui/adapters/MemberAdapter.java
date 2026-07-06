package com.familyvault.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familyvault.databinding.ItemMemberBinding;
import com.familyvault.model.User;

import java.util.List;

/**
 * RecyclerView Adapter for displaying a list of family members.
 * Each item represents a User with name and role.
 */
public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {

    // List of members to be displayed in the RecyclerView
    private final List<User> members;

    /**
     * Constructor to initialize adapter with member list
     *
     * @param members List of User objects
     */
    public MemberAdapter(List<User> members) {
        this.members = members;
    }

    /**
     * Called when RecyclerView needs a new ViewHolder
     * Inflates the item_member layout using ViewBinding
     */
    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMemberBinding binding = ItemMemberBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new MemberViewHolder(binding);
    }

    /**
     * Binds data to the views for the given position
     *
     * @param holder   ViewHolder instance
     * @param position Position of item in list
     */
    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        User member = members.get(position);

        // Set member name
        holder.binding.tvMemberName.setText(member.getFullName());

        // Set member role
        holder.binding.tvMemberRole.setText(member.getRole());
    }

    /**
     * Returns total number of items in the list
     */
    @Override
    public int getItemCount() {
        return members.size();
    }

    /**
     * ViewHolder class that holds the view binding
     * for a single member item
     */
    static class MemberViewHolder extends RecyclerView.ViewHolder {

        // ViewBinding reference for item_member layout
        ItemMemberBinding binding;

        public MemberViewHolder(ItemMemberBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
