package com.example.quickcash3130.controller.notification;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.LocationData;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * manager class handles logic to send and listen to notifications
 * it uses a singleton system, in order to work with mocking for tests
 */
public class AppNotificationManager {
    private static AppNotificationManager instance;

    private RequestQueue requestQueue; //provided by volley library to make a network request

    private static final String CREDENTIALS_FILE_PATH = "key.json";
    //provided by google for sending the notification
    private static final String PUSH_NOTIFICATION_ENDPOINT = "https://fcm.googleapis.com/v1/projects/quick-cash-3130/messages:send";
    // the unique topic where nearby job notifications are sent
    private static final String NEARBY_JOB_NOTIFICATION_TOPIC = "nearby-jobs";
    private static final double LOCATION_NEARBY_MAX_DISTANCE_KM = 20; // max 'nearby' distance is 20 km away


    // private constructor
    private AppNotificationManager(Context context) {
        requestQueue = Volley.newRequestQueue(context);
    }

    /**
     * method gets the singleton instance, creating a new one if not already instantiated
     * @param context the context from which the instance is requested
     * @return the instance of the singleton
     */
    public static AppNotificationManager getInstance(Context context) {
        if (instance == null) {
            instance = new AppNotificationManager(context);
        }
        return instance;
    }

    /**
     * method changes the instance from a valid instance to a mocked fake,
     *    used in testing to avoid needing to directly access the notifications
     * @param mock the mock to set as the new instance
     */
    public static void setInstanceToMock(AppNotificationManager mock) {
        instance = mock;
    }

    /**
     * method drops the instance to be null, for cleanup
     */
    public static void dropInstance() {
        instance = null;
    }


    /**
     * interface defines listener that is used in getAccessToken() method below
     */
    private interface AccessTokenListener {
        void onAccessTokenReceived(String token);
        void onAccessTokenError(Exception exception);
    }

    /**
     * method gets an access token to be used for authorization when sending notifications
     * @param context the context from which the instance is requested
     * @param listener the listener that is called when the token is accessed
     */
    private void getAccessToken(Context context, AccessTokenListener listener) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            try {
                InputStream serviceAccountStream = context.getAssets().open(CREDENTIALS_FILE_PATH);
                GoogleCredentials googleCredentials = GoogleCredentials
                        .fromStream(serviceAccountStream)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));

                googleCredentials.refreshIfExpired(); // This will refresh the token if it's expired
                String token = googleCredentials.getAccessToken().getTokenValue();
                listener.onAccessTokenReceived(token);
                Log.d("token","token"+token);
            } catch (Exception e) {
                listener.onAccessTokenError(e);
            }
        });
        executorService.shutdown();
    }


    /**
     * method creates a notification body for a job posting, in JSON format
     * @param job the job to create the notification for
     * @return the formatted notification body in JSON format
     */
    private JSONObject createNewJobNotificationBody(JobData job) throws JSONException {
        // Build the notification payload
        JSONObject notificationJSONBody = new JSONObject();
        notificationJSONBody.put("title", "New Job Created");
        notificationJSONBody.put("body", "A new job is created in your area.");

        JSONObject dataJSONBody = new JSONObject();
        dataJSONBody.put("jobLocation", job.getLocationName());
        dataJSONBody.put("job_id", job.getJobId());

        JSONObject messageJSONBody = new JSONObject();
        messageJSONBody.put("topic", NEARBY_JOB_NOTIFICATION_TOPIC);
        messageJSONBody.put("notification", notificationJSONBody);
        messageJSONBody.put("data", dataJSONBody);

        JSONObject newJobNotificationBody = new JSONObject();
        newJobNotificationBody.put("message", messageJSONBody);

        // Log the complete JSON payload for debugging
        Log.d("NotificationBody", "JSON Body: " + newJobNotificationBody.toString());

        return newJobNotificationBody;
    }


    /**
     * interface defines callback for sendNotification() method below
     */
    public interface SendCallback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method sends a notification to all listening devices
     * @param context the context from which the notification is being sent
     * @param job the job that has been newly posted
     */
    public void sendNotification(Context context, JobData job, SendCallback callback) {
        getAccessToken(context, new AccessTokenListener() {
            @Override
            public void onAccessTokenReceived(String authToken) {
                try {
                    JSONObject newJobNotificationBody = createNewJobNotificationBody(job);

                    // Create the request
                    JsonObjectRequest request = new JsonObjectRequest(
                            Request.Method.POST,
                            PUSH_NOTIFICATION_ENDPOINT,
                            newJobNotificationBody,
                            response -> callback.resolve(),
                            callback::reject
                    ) {
                        @Override
                        public Map<String, String> getHeaders() throws AuthFailureError {
                            Map<String, String> headers = new HashMap<>();
                            headers.put("Content-Type", "application/json; charset=UTF-8");
                            headers.put("Authorization", "Bearer " + authToken);
                            Log.d("NotificationHeaders", "Headers: " + headers.toString());
                            return headers;
                        }
                    };

                    // Add the request to the queue
                    requestQueue.add(request);

                } catch (JSONException e) {
                    callback.reject(e);
                }
            }

            @Override
            public void onAccessTokenError(Exception e) {
                callback.reject(e);
            }
        });
    }


    /**
     * method listens for any notifications, informing the user if it is for a nearby job
     */
    public void listenForNotification() {
        FirebaseMessaging.getInstance().subscribeToTopic(NEARBY_JOB_NOTIFICATION_TOPIC);
    }


    /**
     * method determines if a job is nearby to the user, by calculating the distance between the two
     * @param context the context from which the calculation is being conducted
     *                this is needed to determine the location of the user
     * @param jobLocation the location of the job
     * @return true if the job is considered nearby to the user
     */
    public boolean isNearby(Context context, LocationData jobLocation) {
        // get the user's current location, returning if none if found
        LocationData currLocation = LocationPermissionManager.getInstance(context).getLocationLastFound();
        if (currLocation == null) { return false; }

        // calculate if the distance is below the maximum threshold of being considered nearby
        double distanceKm = LocationConverterManager
                .calculateDistanceKm(currLocation.getLatLng(), jobLocation.getLatLng());
        return distanceKm <= LOCATION_NEARBY_MAX_DISTANCE_KM;
    }
}
