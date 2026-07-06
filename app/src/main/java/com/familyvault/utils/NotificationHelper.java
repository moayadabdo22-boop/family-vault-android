package com.familyvault.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.familyvault.R;
import com.familyvault.model.TaskItem;
import com.familyvault.ui.DashboardActivity;

/**
 * NotificationHelper is a utility class for handling all notification-related tasks.
 * This includes creating notification channels, showing immediate notifications,
 * and scheduling future notifications using the AlarmManager.
 */
public class NotificationHelper {
    // Unique ID for the general notification channel.
    private static final String CHANNEL_ID = "family_updates";
    // Unique ID for the task reminders channel.
    private static final String CHANNEL_TASKS = "task_reminders";
    // Unique ID for the password updates channel.
    private static final String CHANNEL_PASSWORDS = "password_updates";
    // Unique ID for the note updates channel.
    private static final String CHANNEL_NOTES = "note_updates";

    /**
     * Creates all the necessary notification channels for the app.
     * This is required for Android 8.0 (Oreo) and above. It should be called once when the app starts.
     * @param context The application context.
     */
    public static void createNotificationChannels(Context context) {
        // Notification channels are only available on Android Oreo and higher.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = 
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            // --- Create Family Updates Channel ---
            NotificationChannel updatesChannel = new NotificationChannel(
                CHANNEL_ID, 
                "Family Updates", // User-visible name of the channel.
                NotificationManager.IMPORTANCE_HIGH // Importance level.
            );
            updatesChannel.setDescription("General family updates and notifications");
            notificationManager.createNotificationChannel(updatesChannel);

            // --- Create Task Reminders Channel ---
            NotificationChannel tasksChannel = new NotificationChannel(
                CHANNEL_TASKS, 
                "Task Reminders", 
                NotificationManager.IMPORTANCE_HIGH
            );
            tasksChannel.setDescription("Reminders for your daily tasks");
            notificationManager.createNotificationChannel(tasksChannel);

            // --- Create Password Updates Channel ---
            NotificationChannel passwordsChannel = new NotificationChannel(
                CHANNEL_PASSWORDS, 
                "Password Updates", 
                NotificationManager.IMPORTANCE_DEFAULT
            );
            passwordsChannel.setDescription("Notifications when passwords are added or modified");
            notificationManager.createNotificationChannel(passwordsChannel);

            // --- Create Note Updates Channel ---
            NotificationChannel notesChannel = new NotificationChannel(
                CHANNEL_NOTES, 
                "Note Updates", 
                NotificationManager.IMPORTANCE_DEFAULT
            );
            notesChannel.setDescription("Notifications when notes are added or modified");
            notificationManager.createNotificationChannel(notesChannel);
        }
    }

    /**
     * A convenience method to show a notification on the default "Family Updates" channel.
     * @param context The application context.
     * @param title The title of the notification.
     * @param message The main content of the notification.
     */
    public static void showNotification(Context context, String title, String message) {
        showNotification(context, title, message, CHANNEL_ID);
    }

    /**
     * The main method for building and displaying a notification.
     * @param context The application context.
     * @param title The title of the notification.
     * @param message The main content of the notification.
     * @param channelId The ID of the channel the notification should be sent to.
     */
    public static void showNotification(Context context, String title, String message, String channelId) {
        NotificationManager notificationManager = 
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create an intent that will open the DashboardActivity when the notification is tapped.
        Intent intent = new Intent(context, DashboardActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            // FLAG_IMMUTABLE is required for newer Android versions for security.
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Use NotificationCompat.Builder to construct the notification.
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher) // The small icon that appears in the status bar.
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // For heads-up notifications.
                .setContentIntent(pendingIntent) // The action to perform when tapped.
                .setAutoCancel(true); // Automatically dismiss the notification when tapped.

        // Display the notification. The ID can be any integer.
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    // --- Convenience methods for specific notification types ---

    public static void sendTaskAddedNotification(Context context, String userName, String taskTitle) {
        String message = userName + " " + context.getString(R.string.added_new_task) + ": " + taskTitle;
        showNotification(context, context.getString(R.string.new_task), message, CHANNEL_TASKS);
    }

    public static void sendPasswordAddedNotification(Context context, String userName, String passwordTitle) {
        String message = userName + " " + context.getString(R.string.added_new_password) + ": " + passwordTitle;
        showNotification(context, context.getString(R.string.new_password), message, CHANNEL_PASSWORDS);
    }

    public static void sendNoteAddedNotification(Context context, String userName, String noteTitle) {
        String message = userName + " " + context.getString(R.string.added_new_note) + ": " + noteTitle;
        showNotification(context, context.getString(R.string.new_note), message, CHANNEL_NOTES);
    }

    // --- Methods for scheduling future reminders ---

    public static void scheduleTaskReminder(Context context, TaskItem task) {
        scheduleReminder(context, task.getId(), task.getTitle(), task.getReminderTime());
    }

    public static void scheduleNoteReminder(Context context, com.familyvault.model.NoteItem note) {
        scheduleReminder(context, note.getId(), note.getTitle(), note.getReminderTime());
    }

    /**
     * The main logic for scheduling a future notification using the AlarmManager.
     * @param context The application context.
     * @param id The unique ID of the item (used for the PendingIntent). 
     * @param title The title of the item, to be shown in the reminder notification.
     * @param time The exact time in milliseconds when the reminder should go off.
     */
    private static void scheduleReminder(Context context, String id, String title, long time) {
        // Don't schedule reminders for times in the past.
        if (time <= 0 || time < System.currentTimeMillis()) return;

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        // Create an intent that will be broadcast to the ReminderReceiver class.
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("item_id", id);
        intent.putExtra("item_title", title);
        
        // A PendingIntent is a token that gives another application (in this case, the Android system)
        // the right to perform an action on your behalf.
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context,
            id.hashCode(), // Use the item's hash code as a unique request code for the pending intent.
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Schedule the alarm. The method used depends on the Android version for battery optimization reasons.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // This method ensures the alarm fires at the exact time, even if the device is in Doze mode.
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        }
    }

    /**
     * Cancels a previously scheduled reminder.
     * @param context The application context.
     * @param taskId The ID of the task whose reminder should be canceled.
     */
    public static void cancelTaskReminder(Context context, String taskId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        
        // To cancel an alarm, you must create a PendingIntent that is identical to the one you used to set it.
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.cancel(pendingIntent);
    }
}
