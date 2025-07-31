package com.example.quickcash3130.model;

public class JobWithAppData {
    public final JobData job;
    public final JobApplicationData application;

    public JobWithAppData(JobData job, JobApplicationData application) {
        this.job = job;
        this.application = application;
    }
}