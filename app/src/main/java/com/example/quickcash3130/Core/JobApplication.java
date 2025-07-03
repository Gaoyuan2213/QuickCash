package com.example.quickcash3130.Core;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.ID;

import kotlinx.coroutines.Job;

public class JobApplication {
    public @NonNull String id;
    public @NonNull ID employeeId;
    public @NonNull String message;

    /**
     * Constructor method needed by firebase
     * DO NOT USE!!
     * @see Jobs#newJob
     */
    public JobApplication() {
        // Required by Firebase
    }

    private JobApplication(@NonNull String id, @NonNull ID employeeId, @NonNull String message) {
        this.id = id;
        this.employeeId = employeeId;
        this.message = message;
    }

    /**
     * Constructs a new `JobApplication` object.
     * @param id  The ID of the job application in firebase
     * @param employeeId  The ID of the employee user who posed the job
     * @param message  The message attached to the job application.
     * @return A result representing if the job application was created successfully.
     */
    public Result<JobApplication> newJobApplication(String id, ID employeeId, String message) {

        if (id == null || id.isEmpty()) {
            return Result.err(new NullPointerException("ID is not set!"));
        }

        if (employeeId == null) {
            return Result.err(new NullPointerException("Employer ID is not set!"));
        }

        if (message == null || message.isEmpty()) {
            return Result.err(new NullPointerException("Message is not set!"));
        }

        return Result.ok(new JobApplication(id, employeeId, message));



    }


}