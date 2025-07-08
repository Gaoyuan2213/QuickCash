package com.example.quickcash3130.Models;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.LocationData;
import com.example.quickcash3130.Core.RustTypes.Result;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

import java.io.IOException;
import java.io.Serializable;

@IgnoreExtraProperties
public class JobData implements Serializable {
    private final @NonNull String jobId;
    private final @NonNull String employerId;
    private final @NonNull String title;
    private final @NonNull String description;
    private final @NonNull String category;
    private final @NonNull String duration;
    private final LocationData location;

    public JobData() {
        // Required by Firebase
        this.jobId = "";
        this.employerId = "";
        this.title = "";
        this.description = "";
        this.category = "";
        this.duration = "";
        this.location = null;
    }

    // private constructor for use in factory method
    private JobData(
            @NonNull String jobId,
            @NonNull String employerId,
            @NonNull String title,
            @NonNull String description,
            @NonNull String category,
            @NonNull String duration,
            LocationData location
    ) {

        this.jobId = jobId;
        this.employerId = employerId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.duration = duration;
        this.location = location;
    }

    /**
     * method constructs an ok job data object, or returns an err if one of the required fields are empty
     * @return the job data wrapped in a result, or an err if the input is invalid
     */
    @Exclude
    public static Result<JobData> newJobData(
            String jobId,
            String employerId,
            String title,
            String description,
            String category,
            String duration,
            LocationData location
    ) {

        if (jobId == null || jobId.isBlank()) {
            return Result.err(new Exception("Job ID not given"));
        }
        if (employerId == null || employerId.isBlank()) {
            return Result.err(new Exception("Employer ID not given"));
        }
        return Result.ok(new JobData(
                jobId,
                employerId,
                (title == null || title.isBlank()) ? "Unnamed Job" : title,
                (description == null || description.isBlank()) ? "no description" : description,
                (category == null || category.isBlank()) ? "Not specified" : category,
                (duration == null || duration.isBlank()) ? "Not specified" : duration,
                location
        ));
    }


    //getters
    public @NonNull String getJobId() { return jobId; }
    public @NonNull String getEmployerId() { return employerId; }
    public @NonNull String getTitle() { return title; }
    public @NonNull String getDescription() { return description; }
    public @NonNull String getCategory() { return category; }
    public @NonNull String getDuration() { return duration; }
    public LocationData getLocation() { return location; }

    /**
     * method returns the latitude-longitude coordinate of the job as a LatLng object
     * @return a LatLng object, or null if the location is not set in the jobData
     */
    @Exclude
    public LatLng getLatLng() {
        if (location == null) { return null; }
        return location.getLatLng();
    }

    /**
     * @return the name of the location of the job, the lat-lng coordinates if not specified,
     *    or null if the job's location is not given
     */
    @Exclude
    public String getLocationName() {
        if (location == null) { return null; }
        return location.getName();
    }


    // methods implement default serialization behavior
    private void readObject(java.io.ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }

    private void writeObject(java.io.ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
    }
}