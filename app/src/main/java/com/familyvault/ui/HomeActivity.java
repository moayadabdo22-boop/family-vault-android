package com.familyvault.ui;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.familyvault.R;
import com.familyvault.databinding.ActivityHomeBinding;
import com.familyvault.ui.fragments.NotesFragment;
import com.familyvault.ui.fragments.PasswordsFragment;
import com.familyvault.ui.fragments.TasksFragment;
import com.familyvault.utils.Prefs;
import com.familyvault.utils.ReminderReceiver;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * HomeActivity is the container activity that hosts the main sections of the app:
 * Passwords, Notes, and Tasks. It uses a ViewPager2 with a TabLayout to allow
 * the user to swipe between these sections, each of which is a Fragment.
 */
public class HomeActivity extends AppCompatActivity {

    // View Binding object to easily access UI elements from the layout file.
    private ActivityHomeBinding binding;
    // Helper class to manage SharedPreferences, used to check login status.
    private Prefs prefs;
    // Instances of the fragments to be displayed in the ViewPager.
    private PasswordsFragment passwordsFragment;
    private NotesFragment notesFragment;
    private TasksFragment tasksFragment;

    /**
     * This method is called when the activity is first created.
     * It sets up the toolbar, ViewPager, and Floating Action Button.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = new Prefs(this);

        // If the user is not logged in, redirect them to the LoginActivity.
        if (!prefs.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Set up the app's toolbar.
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        // The navigation icon (back arrow) will simply finish the activity.
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        initViewPager();
        
        // Check if the activity was started with an intent to open a specific fragment.
        String fragmentToOpen = getIntent().getStringExtra("fragment");
        if (fragmentToOpen != null) {
            switch (fragmentToOpen) {
                case "passwords": binding.viewPager.setCurrentItem(0, false); break;
                case "notes": binding.viewPager.setCurrentItem(1, false); break;
                case "tasks": binding.viewPager.setCurrentItem(2, false); break;
            }
        }

        initFab();
        initToolbar();
        setupReminders();
    }

    /**
     * Initializes the click listener for the logout button in the toolbar.
     */
    private void initToolbar() {
        binding.btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }

    /**
     * Sets up the ViewPager2 and connects it to the TabLayout.
     */
    private void initViewPager() {
        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(this);
        binding.viewPager.setAdapter(sectionsPagerAdapter);
        // Set the number of fragments to keep in memory to avoid constant recreation.
        binding.viewPager.setOffscreenPageLimit(3);

        // TabLayoutMediator links the TabLayout with the ViewPager2.
        new TabLayoutMediator(
                binding.tabLayout,
                binding.viewPager,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override
                    public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        // Set the text for each tab based on its position.
                        switch (position) {
                            case 0: tab.setText(getString(R.string.password_item_hint)); break;
                            case 1: tab.setText(getString(R.string.content_hint)); break;
                            case 2: tab.setText(getString(R.string.daily_tasks)); break;
                        }
                    }
                }
        ).attach();
    }

    /**
     * Initializes the Floating Action Button (FAB). The FAB's action depends on which
     * fragment is currently visible in the ViewPager.
     */
    private void initFab() {
        binding.fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentItem = binding.viewPager.getCurrentItem();
                // If the Passwords fragment is visible, call its 'showAddDialog' method.
                if (currentItem == 0 && passwordsFragment != null) {
                    passwordsFragment.showAddDialog();
                // If the Notes fragment is visible, call its 'showAddDialog' method.
                } else if (currentItem == 1 && notesFragment != null) {
                    notesFragment.showAddDialog();
                // If the Tasks fragment is visible, call its 'showAddDialog' method.
                } else if (currentItem == 2 && tasksFragment != null) {
                    tasksFragment.showAddDialog();
                }
            }
        });
    }

    /**
     * Sets up a repeating alarm that will trigger a broadcast to show reminders.
     */
    private void setupReminders() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        
        // Set the alarm to repeat approximately every 2 hours.
        long interval = 2 * 60 * 60 * 1000;
        alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + interval, interval, pendingIntent);
    }

    /**
     * Inflates the options menu for the toolbar.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    /**
     * Handles clicks on items in the options menu.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_members) {
            startActivity(new Intent(this, MembersActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Logs the user out by clearing their session data and redirecting to the LoginActivity.
     */
    private void logout() {
        prefs.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    /**
     * A custom FragmentStateAdapter that provides the fragments for the ViewPager.
     */
    private class SectionsPagerAdapter extends FragmentStateAdapter {
        public SectionsPagerAdapter(AppCompatActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            // Create and return the correct fragment based on the position (tab index).
            switch (position) {
                case 0: 
                    passwordsFragment = new PasswordsFragment();
                    return passwordsFragment;
                case 1:
                    notesFragment = new NotesFragment();
                    return notesFragment;
                case 2:
                    tasksFragment = new TasksFragment();
                    return tasksFragment;
                default:
                    // Fallback to the first fragment.
                    return new PasswordsFragment();
            }
        }

        @Override
        public int getItemCount() {
            // The total number of tabs/fragments.
            return 3;
        }
    }

    /**
     * Standard back button behavior.
     */
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
