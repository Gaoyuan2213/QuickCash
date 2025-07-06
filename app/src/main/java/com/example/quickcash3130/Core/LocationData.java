package com.example.quickcash3130.Core;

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
}
