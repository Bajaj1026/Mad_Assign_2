package com.example.medianotesapp;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class ReminderWorker extends Worker {

    private static final String CHANNEL_ID = "notes_reminder_channel";
    private static final int NOTIFICATION_ID_BASE = 2002;
    private static final String REMINDER_MESSAGE = "Check your notes and stay prepared";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        NotesDatabaseHelper dbHelper = new NotesDatabaseHelper(getApplicationContext());
        Cursor cursor = null;
        try {
            cursor = dbHelper.getReminderNotes();
            if (cursor != null && cursor.getCount() > 0) {
                int idIndex = cursor.getColumnIndex(NotesDatabaseHelper.COL_ID);
                int titleIndex = cursor.getColumnIndex(NotesDatabaseHelper.COL_TITLE);
                int descIndex = cursor.getColumnIndex(NotesDatabaseHelper.COL_DESCRIPTION);

                while (cursor.moveToNext()) {
                    int noteId = idIndex >= 0 ? cursor.getInt(idIndex) : -1;
                    String noteTitle = titleIndex >= 0 && !cursor.isNull(titleIndex)
                            ? cursor.getString(titleIndex)
                            : "Reminder";
                    String noteDescription = descIndex >= 0 && !cursor.isNull(descIndex)
                            ? cursor.getString(descIndex)
                            : "No description";

                    boolean sent = showReminderNotification(noteId, noteTitle, noteDescription);

                    if (sent && noteId > 0) {
                        dbHelper.updateReminderFlag(noteId, 0);
                    }
                }
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            dbHelper.close();
        }
        return Result.success();
    }

        private boolean showReminderNotification(int noteId, String noteTitle, String noteDescription) {
        createNotificationChannel();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(getApplicationContext(),
                        Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                getApplicationContext(),
                Math.max(noteId, 0),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String safeTitle = (noteTitle == null || noteTitle.trim().isEmpty()) ? "Reminder" : noteTitle;
        String safeDescription = (noteDescription == null || noteDescription.trim().isEmpty())
                ? "No description"
                : noteDescription;
        String notificationTitle = "Reminder: " + safeTitle;
        String bigText = REMINDER_MESSAGE + "\n\nNote: " + safeTitle + "\nDetails: " + safeDescription;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(notificationTitle)
                .setContentText(REMINDER_MESSAGE)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(bigText))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        int notificationId = noteId > 0 ? (NOTIFICATION_ID_BASE + noteId) : NOTIFICATION_ID_BASE;
        NotificationManagerCompat.from(getApplicationContext()).notify(notificationId, builder.build());
        return true;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Notes Reminder Channel",
                    NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager manager = getApplicationContext().getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
