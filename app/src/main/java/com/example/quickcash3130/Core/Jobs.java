package com.example.quickcash3130.Core;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.ID;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.google.type.LatLng;

public class Jobs {
    public @NonNull String id;
    public @NonNull ID employerId;
    public @NonNull String title;
    public @NonNull String description;
    public String category;
    public String duration;
    // public LatLng location;

    /**
     * Constructor method needed by firebase
     * DO NOT USE!!
     * @see Jobs#newJob
     */
    public Jobs() {
        // Required by Firebase
    }

    private Jobs(
            @NonNull String jobId,
            @NonNull ID employerId,
            String title,
            String description,
            // @NonNull LatLng location,
            String category,
            String duration
    ) {
        this.id = jobId;
        this.employerId = employerId;

        this.title = title.trim();
        this.description = description.trim();
        this.category = category.trim();
        this.duration = duration.trim();
    }

    /**
     * Constructs a new `Jobs` object from parameters.
     * @param jobId  The firebase ID of the job.
     * @param employerId  The User ID of the employer
     * @param title  The title of the job posting
     * @param description  The description associated with the job posting
     * @param category  The category of the job posting
     * @param duration  A string representing when the job posting is valid for.
     * @return  A result representing either a successfully construct job or the error.
     */
    public static Result<Jobs> newJob(
            String jobId,
            ID employerId,
            String title,
            String description,
            // @NonNull LatLng location,
            String category,
            String duration
    ) {

        if (title.isEmpty()) {
            return Result.err(new RuntimeException("`Title` isn't set!"));
        }

        if (description.isEmpty()) {
            return Result.err(new RuntimeException("`Description` isn't set!"));
        }

        if (category.isEmpty()) {
            return Result.err(new RuntimeException("`Category` isn't set!"));
        }

        if (duration.isEmpty()) {
            return Result.err(new RuntimeException("`Duration` isn't set!"));
        }

        Jobs outJob = new Jobs(
                jobId,
                employerId,
                title,
                description,
                category,
                duration
        );

        return Result.ok(outJob);

    }
}