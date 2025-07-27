package com.example.quickcash3130.model;

import androidx.annotation.NonNull;

import com.example.quickcash3130.util.rusttype.Result;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

import java.io.IOException;
import java.io.Serializable;

@IgnoreExtraProperties
/**
 * This class represents a job that has been posted by an employer.
 */
public class JobData implements Serializable {
    private final @NonNull String jobId;
    private final @NonNull String employerId;
    private final @NonNull String title;
    private final @NonNull String description;
    private final @NonNull String category;
    private final @NonNull String duration;
    private final LocationData location;
    private final long timestamp;

    public JobData() {
        // Required by Firebase
        this.jobId = "";
        this.employerId = "";
        this.title = "";
        this.description = "";
        this.category = "";
        this.duration = "";
        this.location = null;
        this.timestamp = 0;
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
        this.timestamp = System.currentTimeMillis();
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
    /**
     * Returns the instance's job ID.
     * @return the instance's job ID.
     */
    public @NonNull String getJobId() { return jobId; }
    /**
     * Returns the instance's employer ID
     * @return the instance's employer ID
     */
    public @NonNull String getEmployerId() { return employerId; }
    /**
     * Returns the instance's title
     * @return the instance's title
     */
    public @NonNull String getTitle() { return title; }
    /**
     * Returns the instance's description
     * @return the instance's description
     */
    public @NonNull String getDescription() { return description; }
    /**
     * Returns the instance's category
     * @return the instance's category
     */
    public @NonNull String getCategory() { return category; }
    /**
     * Returns the instance's duration
     * @return the instance's duration
     */
    public @NonNull String getDuration() { return duration; }
    /**
     * Returns the instance's location.
     * @return the instance's location.
     */
    public LocationData getLocation() { return location; }

    /**
     * Returns the instance's timestamp.
     * @return the instance's timestamp.
     */
    public long getTimestamp() { return timestamp; }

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
