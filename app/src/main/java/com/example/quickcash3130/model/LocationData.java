package com.example.quickcash3130.model;

import androidx.annotation.NonNull;

import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

import java.io.IOException;
import java.io.Serializable;

@IgnoreExtraProperties
/**
 * This class represents location data.
 * This class not only includes the location itself (lat + long)
 * but also contains a name for the specified location.
 */
public class LocationData implements Serializable {
    private final double latitude;
    private final double longitude;
    private final @NonNull String name;

    public LocationData() {
        // needed for Firebase
        latitude = 0.0;
        longitude = 0.0;
        name = "";
    }

    /**
     * Constructor for LocationData.
     * @param latitude  The Latitude specified.
     * @param longitude The Longitude specified.
     * @param name      The name of the location. If null, defaults to the the location itself.
     */
    public LocationData(double latitude, double longitude, String name) {
        this.latitude = latitude;
        this.longitude = longitude;
        // if the name is not given, store the lat-lng coordinates as the name
        this.name = name == null
                ? String.format("(%.2f, %.2f)", latitude, longitude)
                : name;
    }

    //getters
    /**
     * Returns the location's latitude
     * @return A double representing the latitude
     */
    public double getLatitude() { return latitude; }
    /**
     * Returns the location's longitude
     * @return A double representing the longitude
     */
    public double getLongitude() { return longitude; }
    /**
     * Returns the location's name
     * @return A String representing the name of the location.
     */
    public @NonNull String getName() { return name; }

    /**
     * method bundles the latitude and longitude into a LatLng object
     * @return a LatLng object of the latitude-longitude coordinate of this location data
     */
    @Exclude
    public LatLng getLatLng() { return new LatLng(latitude, longitude); }


    // methods implement default serialization behavior
    private void readObject(java.io.ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }

    private void writeObject(java.io.ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
    }
}
