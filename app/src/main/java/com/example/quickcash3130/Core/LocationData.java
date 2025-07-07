package com.example.quickcash3130.Core;

import com.google.android.gms.maps.model.LatLng;

public class LocationData {
    private double latitude;
    private double longitude;
    private String name;

    public LocationData(double latitude, double longitude, String name) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.name = name;
    }

    //getters
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getName() { return name; }

    /**
     * method bundles the latitude and longitude into a LatLng object
     * @return a LatLng object of the latitude-longitude coordinate of this location data
     */
    public LatLng getLatLng() { return new LatLng(latitude, longitude); }
}
