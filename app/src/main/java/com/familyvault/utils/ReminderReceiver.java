package com.familyvault.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.familyvault.R;
import com.familyvault.ui.DashboardActivity;

/**
 * ReminderReceiver is a BroadcastReceiver that listens for alarms set by the AlarmManager.
 * When an alarm goes off, the `onReceive` method of this class is executed by the Android system.
 * Its purpose is to show a reminder notification to the user.
 */
public class ReminderReceiver extends BroadcastReceiver {
    // The ID for the notification channel used by this receiver.
    private static final String CHANNEL_ID = "task_reminders";

    /**
     * This method is called when the BroadcastReceiver is receiving an Intent broadcast.
     * In this case, it's triggered by the AlarmManager at the scheduled reminder time.
     * @param context The Context in which the receiver is running.
     * @param intent The Intent being received, which contains the reminder details.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        // Extract the reminder details (ID and title) from the intent.
        String itemId = intent.getStringExtra("item_id");
        String itemTitle = intent.getStringExtra("item_title");
        
        // This is for backward compatibility with older versions of the code that might have used "task_title".
        if (itemTitle == null) itemTitle = intent.getStringExtra("task_title");
        
        // If we have a valid title, show the reminder notification.
        if (itemTitle != null && !itemTitle.isEmpty()) {
            showTaskReminder(context, itemTitle);
        }
    }

    /**
     * Builds and displays the actual reminder notification.
     * @param context The application context.
     * @param taskTitle The title of the task to be shown in the notification content.
     */
    private void showTaskReminder(Context context, String taskTitle) {
        NotificationManager notificationManager = 
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // On Android 8.0 (Oreo) and higher, all notifications must be assigned to a channel.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, 
                "Task Reminders", 
                NotificationManager.IMPORTANCE_HIGH // High importance makes it a heads-up notification.
            );
            channel.setDescription("Reminders for your daily tasks");
            notificationManager.createNotificationChannel(channel);
        }

        // Create an intent that will open the app when the user taps the notification.
        Intent intent = new Intent(context, DashboardActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Build the notification using NotificationCompat.Builder for backward compatibility.
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(context.getString(R.string.task_reminder))
                .setContentText(taskTitle)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(taskTitle)) // Allows for longer text.
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent) // The action to perform when tapped.
                .setAutoCancel(true) // Dismiss the notification on tap.
                .setVibrate(new long[]{0, 500, 200, 500}); // Vibrate pattern.

        // Display the notification. The ID can be any integer, using the hash code makes it semi-unique.
        notificationManager.notify(taskTitle.hashCode(), builder.build());
    }
}
