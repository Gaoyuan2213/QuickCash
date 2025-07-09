package com.example.quickcash3130.model;

import androidx.annotation.NonNull;

import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

import java.io.IOException;
import java.io.Serializable;

@IgnoreExtraProperties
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

    public LocationData(double latitude, double longitude, String name) {
        this.latitude = latitude;
        this.longitude = longitude;
        // if the name is not given, store the lat-lng coordinates as the name
        this.name = name == null
                ? String.format("(%.2f, %.2f)", latitude, longitude)
                : name;
    }

    //getters
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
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
