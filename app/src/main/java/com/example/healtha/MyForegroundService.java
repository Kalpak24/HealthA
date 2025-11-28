package com.example.healtha;

import static android.content.Intent.getIntent;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MyForegroundService extends Service {
    private static final String TAG = "MyForegroundService";
    private static final String CHANNEL_ID = "ForegroundServiceChannel";

    private boolean isRunning = false;
    //    private DatabaseReference remindersRef = FirebaseDatabase.getInstance();
    private DatabaseReference database;
    private FirebaseAuth auth = FirebaseAuth.getInstance();
//    private String moodm = getIntent().getStringExtra("mood");

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, createNotification("Health Reminder", "Service is running"));

        isRunning = true;
        startListeningToFirebase();
    }

    private void startListeningToFirebase() {
        if (auth.getCurrentUser() != null) {
            String email = auth.getCurrentUser().getEmail();
            String sanitizedEmail = email.replace(".", "_");
            database = FirebaseDatabase
                    .getInstance()
                    .getReference("health")
                    .child("sch")
                    .child(sanitizedEmail);
        }
//        String userId = "your_user_id"; // Replace with Firebase Auth or static user ID
//        database = FirebaseDatabase.getInstance().getReference("users").child(userId).child("hood");

        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot reminderSnapshot : snapshot.getChildren()) {
                    String key = reminderSnapshot.getKey();
                    String activity = reminderSnapshot.child("activity").getValue(String.class);
                    String time = reminderSnapshot.child("time").getValue(String.class);
                    Boolean reminder = reminderSnapshot.child("reminder").getValue(Boolean.class);
                    List<String> days = new ArrayList<>();
                    for (DataSnapshot day : reminderSnapshot.child("days").getChildren()) {
                        days.add(day.getValue(String.class));
                    }

                    if (Boolean.TRUE.equals(reminder) && time != null && activity != null) {
                        int notificationId = (key + activity).hashCode();
                        checkReminderTime(time, activity, notificationId, days);

                    }
                }
            }


//            @Override
//            public void onDataChange(@NonNull DataSnapshot snapshot) {
//                for (DataSnapshot reminderSnapshot : snapshot.getChildren()) {
//                    String key = reminderSnapshot.getKey();
//                    String activity = reminderSnapshot.child("activity").getValue(String.class);
//                    String time = reminderSnapshot.child("time").getValue(String.class);
//                    Boolean reminder = reminderSnapshot.child("reminder").getValue(Boolean.class);
//
//                    if (Boolean.TRUE.equals(reminder) && time != null && activity != null) {
//                        checkReminderTime(time, activity, key.hashCode());
//                    }
//                }
//            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Firebase error: " + error.getMessage());
            }
        });
    }

    private void checkReminderTime(String reminderTime, String activity, int notificationId, List<String> days) {
        new Thread(() -> {
            while (isRunning) {
                try {
                    Calendar now = Calendar.getInstance();
                    int currentHour = now.get(Calendar.HOUR_OF_DAY);
                    int currentMinute = now.get(Calendar.MINUTE);
                    String currentDay = now.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH); // e.g. "Fri"

                    String[] parts = reminderTime.split(":");
                    int alarmHour = Integer.parseInt(parts[0]);
                    int alarmMinute = Integer.parseInt(parts[1]);

                    if (currentHour == alarmHour && currentMinute == alarmMinute && days.contains(currentDay)) {
                        sendNotification("Reminder: " + activity, "Activity: " + activity + " is scheduled now.", notificationId);
                        Thread.sleep(60000); // Avoid duplicates for the minute
                    } else {
                        Thread.sleep(5000);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error checking time: " + e.getMessage());
                }
            }
        }).start();
    }


//    private void checkReminderTime(String reminderTime, String activity, int notificationId) {
//        new Thread(() -> {
//            while (isRunning) {
//                try {
//                    Calendar now = Calendar.getInstance();
//                    int currentHour = now.get(Calendar.HOUR_OF_DAY);
//                    int currentMinute = now.get(Calendar.MINUTE);
//
//                    // Assume time format is HH:mm (e.g. 09:30)
//                    String[] parts = reminderTime.split(":");
//                    int alarmHour = Integer.parseInt(parts[0]);
//                    int alarmMinute = Integer.parseInt(parts[1]);
//
//                    if (currentHour == alarmHour && currentMinute == alarmMinute) {
//                        sendNotification("Reminder: " + activity, "It's time for your scheduled activity.", notificationId);
//
//                        // Sleep for 60 seconds to avoid duplicate alerts
//                        Thread.sleep(60000);
//                    } else {
//                        Thread.sleep(5000);
//                    }
//
//                } catch (Exception e) {
//                    Log.e(TAG, "Time check error: " + e.getMessage());
//                }
//            }
//        }).start();
//    }

    private void sendNotification(String title, String message, int notificationId) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .build();
        if (manager != null) {
            manager.notify(notificationId, notification);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isRunning = false;
        Log.d(TAG, "Service destroyed");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification createNotification(String title, String message) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }
}