package com.example.quickcash3130.view;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.example.quickcash3130.R;
import com.example.quickcash3130.controller.notification.AppNotificationManager;
import com.example.quickcash3130.model.JobData;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.util.Base64;
import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "NotificationReceived";

    //creating a token, registering with the firebase messaging service
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FCM Token", "Token: " + token);
    }

    //main method
    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);
        Log.d("message received","received"+message);
        // If the notification message received is null, return. safety check
        if (message.getNotification() == null) {
            return;
        }

        // Extract fields from the notification message.
        final String title = message.getNotification().getTitle();
        final String body = message.getNotification().getBody();

        //getting the data
        final Map<String, String> data = message.getData();
        Log.d(TAG, "Title: " + title + ", Body: " + body + ", Data: " + data);

        // get and decode the job data from the message
        JobData job;
        try {
            String jobString = data.get("job");
            byte[] jobStringBytes = Base64.getDecoder().decode(jobString);
            ByteArrayInputStream jobBais = new ByteArrayInputStream(jobStringBytes);
            ObjectInputStream jobOis = new ObjectInputStream(jobBais);
            job = (JobData) jobOis.readObject();
            jobBais.close();
            jobOis.close();
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse job data");
            return;
        }

        if (!AppNotificationManager.getInstance(this).isNearby(this, job.getLocation())) {
            Log.d(TAG, "Notification for job that is not nearby");
            return;
        }

        // Create an intent to start activity when the notification is clicked.
        Intent intent = new Intent(this, JobDetailsActivity.class);
        intent.putExtra("job", job);

        //based on the flag, the notification will be displayed
        PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 10, intent,  PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);

        // Create a notification that will be displayed in the notification tray.
        NotificationCompat.Builder notificationBuilder =
            new NotificationCompat.Builder(this, AppNotificationManager.NEARBY_JOB_NOTIFICATION_TOPIC)
                .setSmallIcon(R.drawable.gcm_icon)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        // Add the intent to the notification.
        notificationBuilder.setContentIntent(pendingIntent);

        // Notification manager to display the notification.
        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        int id = (int) System.currentTimeMillis();
        if (notificationManager == null) {
            Log.e("NotificationError", "NotificationManager is null.");
            return;
        }

        // If the build version is greater than, put the notification in a channel.
        //grouping the notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(AppNotificationManager.NEARBY_JOB_NOTIFICATION_TOPIC, AppNotificationManager.NEARBY_JOB_NOTIFICATION_TOPIC, NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // Display the push notification.
        notificationManager.notify(id, notificationBuilder.build());
    }
}
