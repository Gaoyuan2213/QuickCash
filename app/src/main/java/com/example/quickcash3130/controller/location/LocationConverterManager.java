package com.example.quickcash3130.controller.location;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.maps.model.LatLng;
import com.google.maps.android.SphericalUtil;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * utility class defines methods to convert between latitude-longitude coordinates and location names
 * it is static since it does not need to be mocked, and so does not need to be a singleton
 */
public final class LocationConverterManager {
    private static final String TAG = "LocationConverter";


    // instance cannot be initialized, utility class
    private LocationConverterManager() { }


    /**
     * methods converts a latitude and longitude into a human-readable location name
     * @param context the context of the caller
     * @param latitude the latitude of the location
     * @param longitude the longitude of the location
     * @return a string representing the location using words
     */
    public static String getLocationNameFromLatLng(Context context, double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);

                // Try to get a meaningful location string
                String locality = address.getLocality(); // City
                String subLocality = address.getSubLocality(); // Neighborhood
                String thoroughfare = address.getThoroughfare(); // Street name
                String adminArea = address.getAdminArea(); // State/Province

                // Build location string with available components
                if (thoroughfare != null && !thoroughfare.isEmpty()) {
                    if (locality != null && !locality.isEmpty()) {
                        return thoroughfare + ", " + locality;
                    }
                    return thoroughfare;
                } else if (subLocality != null && !subLocality.isEmpty()) {
                    if (locality != null && !locality.isEmpty()) {
                        return subLocality + ", " + locality;
                    }
                    return subLocality;
                } else if (locality != null && !locality.isEmpty()) {
                    if (adminArea != null && !adminArea.isEmpty()) {
                        return locality + ", " + adminArea;
                    }
                    return locality;
                } else if (adminArea != null && !adminArea.isEmpty()) {
                    return adminArea;
                }
            }
        } catch (IOException e) {
            Log.d(TAG, "Geocoder error: " + e.getMessage());
        }

        // Fallback to coordinates if geocoding fails
        return String.format("Location detected (%.4f, %.4f)", latitude, longitude);
    }


    /**
     * methods converts a human-readable location name into a latitude-longitude coordinate
     * @param context the context of the caller
     * @param locationName the name of the location
     * @return the latitude-longitude coordinate
     */
    public static LatLng getLocationLatLngFromName(Context context, String locationName) {
        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocationName(locationName, 1);

            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                return new LatLng(address.getLatitude(), address.getLongitude());
            }
        } catch (IOException e) {
            Log.d(TAG, "Geocoder error: " + e.getMessage());
        }

        // fail if geocoding fails
        return null;
    }


    /**
     * method calculates the distance between two latitude-longitude coordinates, in kilometers
     * @param a the starting latitude-longitude coordinate
     * @param b the ending latitude-longitude coordinate
     */
    public static double calculateDistanceKm(@NonNull LatLng a, @NonNull LatLng b) {
        return SphericalUtil.computeDistanceBetween(a, b) / 1000; // convert from m to km
    }
}
