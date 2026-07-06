package com.familyvault.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.familyvault.databinding.ActivityMembersBinding;
import com.familyvault.model.User;
import com.familyvault.ui.adapters.MemberAdapter;
import com.familyvault.utils.Prefs;
import java.util.ArrayList;
import java.util.List;

public class MembersActivity extends AppCompatActivity {
    private ActivityMembersBinding binding;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMembersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new Prefs(this);
        
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();
    }

    private void setupRecyclerView() {
        User currentUser = prefs.getCurrentUser();
        List<User> allUsers = prefs.getAllUsers();
        List<User> familyMembers = new ArrayList<>();
        
        if (currentUser != null && currentUser.getFamilyCode() != null) {
            for (User user : allUsers) {
                if (currentUser.getFamilyCode().equals(user.getFamilyCode())) {
                    familyMembers.add(user);
                }
            }
        }

        binding.rvMembers.setLayoutManager(new LinearLayoutManager(this));
        MemberAdapter adapter = new MemberAdapter(familyMembers);
        binding.rvMembers.setAdapter(adapter);
    }
}
