package com.example.quickcash3130.Models;

public class JobData {
    public String jobId;
    public String employerId;
    public String title;
    public String description;
    public String category;
    public String duration;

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
    }
}
