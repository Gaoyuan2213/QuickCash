package com.example.quickcash3130.controller.notification;

import android.content.Context;

import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.model.LocationData;

/**
 * manager class handles logic to send and listen to notifications
 * it uses a singleton system, in order to work with mocking for tests
 */
public class AppNotificationManager {
    private static AppNotificationManager instance;

    private static final double LOCATION_NEARBY_MAX_DISTANCE_KM = 20; // max 'nearby' distance is 20 km away

    private AppNotificationManager() {
        // private constructor
    }

    /**
     * method gets the singleton instance, creating a new one if not already instantiated
     * @return the instance of the singleton
     */
    public static AppNotificationManager getInstance() {
        if (instance == null) {
            instance = new AppNotificationManager();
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
     * method sends a notification to all listening devices
     */
    public void sendNotification() {

    }


    /**
     * method listens for any notifications, informing the user if it is for a nearby job
     */
    public void listenForNotification() {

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
