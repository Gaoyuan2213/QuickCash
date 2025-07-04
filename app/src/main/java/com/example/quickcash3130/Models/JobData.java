package com.example.quickcash3130.Models;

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
}
