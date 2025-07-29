package com.example.quickcash3130.controller.location;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.quickcash3130.model.LocationData;

import java.util.HashSet;
import java.util.Set;

/**
 * class is a singleton-based class that encapsulates Location logic,
 *    and works with mocking so that tests can bypass access to Google Location
 */
public class LocationPermissionManager {

    private static LocationPermissionManager instance; // the instance of the singleton

    private final LocationManager locationManager; // Manages location services
    private final LocationListener locationListener; // Listens for location updates
    private boolean isListening; // true if the location listener has been setup in the location manager
    private LocationData locationData; // the most recently fetched location
    private final Set<Listener> listeners;

    private static final int LOCATION_LISTENER_MIN_TIME = 0;
    private static final int LOCATION_LISTENER_MIN_DISTANCE = 10;
    private static final String TAG = "LocationPermission";


    private LocationPermissionManager(Context context) {
         this.locationListener = location -> {
            LocationPermissionManager.this.updateListeners(context, location);
        };
        this.locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        this.isListening = false; // not listening yet when the manager is first constructed
        this.listeners = new HashSet<>();
    }

    /**
     * method gets the instance of the singleton, instantiating it if it does not yet exist
     * @return the instance of the singleton
     */
    public static LocationPermissionManager getInstance(Context context) {
        if (instance == null) {
            instance = new LocationPermissionManager(context);
        }
        return instance;
    }

    /**
     * method changes the instance from a valid instance to a mocked fake,
     *    used in testing to avoid needing to directly access the Location
     * @param mock the mock to set as the new instance
     */
    public static void setInstanceToMock(LocationPermissionManager mock) {
        instance = mock;
    }

    /**
     * method drops the instance to be null, for cleanup
     */
    public static void dropInstance() {
        instance = null;
    }


    /**
     * interface defines the listener that is called every time location is updated
     */
    @FunctionalInterface
    public interface Listener {
        void invoke(@NonNull LocationData locationData);
    }

    /**
     * method adds a listener to the list of listeners to update every time location is updated
     * @param listener the listener to add
     */
    private void addListener(Listener listener) {
        this.listeners.add(listener);
    }

    /**
     * method removes a listener from the list of listeners
     * @param listener the listener to remove
     */
    public void removeListener(Listener listener) {
        Log.d(TAG, "before removal: " + this.listeners.size() + " listeners");
        this.listeners.remove(listener);
        Log.d(TAG, "after removal: " + this.listeners.size() + " listeners");
    }

    /**
     * method updates all listeners currently in the manager, passing the new location to them
     * @param location the new location
     */
    private void updateListeners(Context context, Location location) {
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();
        String locationName = LocationConverterManager.getLocationNameFromLatLng(context, latitude, longitude);
        this.locationData = new LocationData(latitude, longitude, locationName);
        Log.d(TAG, "new location: " + locationName);
        for (Listener listener : this.listeners) {
            listener.invoke(locationData);
        }
    }


    /**
     * interface defines callback used in the setupPermissionRequestLauncher() method below
     */
    public interface PermissionCallback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method sets up the permission request launcher so that location permissions can be requested
     *    if not given when getLocation() is called
     * @param activity a reference to the calling activity
     * @param callback the callback that is called when the permission is given or rejected
     * @return the activity result launcher that when launched will show a popup request for location permission
     */
    // okay to suppress missing permission since it explicitly checks
    @SuppressLint("MissingPermission")
    public ActivityResultLauncher<String[]> setupPermissionRequestLauncher(AppCompatActivity activity, PermissionCallback callback) {
        return activity.registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                if ((fineLocationGranted != null && fineLocationGranted) ||
                    (coarseLocationGranted != null && coarseLocationGranted)) {

                    LocationPermissionManager.this.isListening = true;
                    this.locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        LOCATION_LISTENER_MIN_TIME,
                        LOCATION_LISTENER_MIN_DISTANCE,
                        locationListener
                    );
                    this.locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        LOCATION_LISTENER_MIN_TIME,
                        LOCATION_LISTENER_MIN_DISTANCE,
                        locationListener
                    );

                    callback.resolve();

                } else {
                    callback.reject(new Exception("Permission not given"));
                }
            }
        );
    }


    /**
     * method requests the user for permission to use their location if not yet granted
     * MUST be called in onStart, otherwise will crash
     * @param activity a reference to the calling activity
     * @param callback the callback that is called when the permission is given or rejected
     */
    public void requestPermission(AppCompatActivity activity, PermissionCallback callback) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityResultLauncher<String[]> permissionRequestLauncher = setupPermissionRequestLauncher(activity, callback);
            permissionRequestLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            });

        } else {
            if (!this.isListening) {
                this.isListening = true;
                this.locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    LOCATION_LISTENER_MIN_TIME,
                    LOCATION_LISTENER_MIN_DISTANCE,
                    locationListener
                );
                this.locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    LOCATION_LISTENER_MIN_TIME,
                    LOCATION_LISTENER_MIN_DISTANCE,
                    locationListener
                );
            }
        }
    }


    /**
     * method passes the location to a listener every time it is updated,
     *    and immediately if a valid location has previously been found
     * @param listener the listener to call every time the location is updated
     */
    public void getLocation(Listener listener) {
        // begin the listener
        addListener(listener);

        // if a valid location has previously been found, call it immediately
        if (this.locationData != null) {
            listener.invoke(this.locationData);
        }
    }


    /**
     * method tries to get the location of the user, requesting permission if not granted
     * MUST NOT be called in onResume, as doing so will lead to an infinite loop and cause a crash
     * @param context the context from which the location is being requested
     * @param permissionRequestLauncher the constructed launcher that will show a request popup on launch
     * @param listener the listener to run when ever time the location is updated, and immediately if found prior
     */
    public void getLocationWithPermission(Context context, ActivityResultLauncher<String[]> permissionRequestLauncher, Listener listener) {
        // if permission is not yet given, show a request popup
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
            && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            permissionRequestLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            });

            return;
        }

        addListener(listener);
        if (this.locationData != null) {
            listener.invoke(this.locationData);
        }
    }


    /**
     * method get the location last found for the user, or null if no location has been found
     * @return the location latest stored in the manager instance, or null if none has been found
     */
    public LocationData getLocationLastFound() {
        return this.locationData;
    }
}
