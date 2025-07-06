package com.example.quickcash3130.Models;

import com.google.android.gms.maps.model.LatLng;

public class JobData {
    public String jobId;
    public String employerId;
    public String title;
    public String description;
    public String category;
    public String duration;
    public double latitude;
    public double longitude;
    public String locationName;

    public JobData() {
        // Required by Firebase
    }

    public JobData(String jobId, String employerId, String title, String description, String category, String duration) {
        this.jobId = jobId;
        this.employerId = employerId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.duration = duration;
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.locationName = "Location not set";
    }

    public JobData(String jobId, String employerId, String title, String description, String category, String duration, double latitude, double longitude, String locationName) {
        this.jobId = jobId;
        this.employerId = employerId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.duration = duration;
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationName = locationName;
    }

    /**
     * method returns the latitude-longitude coordinate of the job as a LatLng object
     * @return a LatLng object, or null if the location is not set in the jobData
     */
    public LatLng getLatLng() {
        if (latitude == 0.0 && longitude == 0.0) { return null; }
        return new LatLng(latitude, longitude);
    }
}
