package com.example.quickcash3130.model;

import androidx.annotation.NonNull;
import com.example.quickcash3130.util.rusttype.Result;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

import java.io.IOException;
import java.io.Serializable;

@IgnoreExtraProperties
/**
 * This class represents a job application (when an employee applies for a job).
 * This holds all the information applicable to the application itself.
 */
public class JobApplicationData implements Serializable {
    private final @NonNull String id;
    private final @NonNull String jobId;
    private final @NonNull String employeeId;
    private final @NonNull String employeeName;
    private final @NonNull String message;
    private final @NonNull String status;

    /**
     * Constructor method needed by firebase.
     * DO NOT USE!!
     *
     * @see #newJobApplication
     */
    public JobApplicationData() {
        // Required by Firebase. Initialize to non-null defaults if possible,
        // though Firebase will overwrite them.
        this.id = "";
        this.jobId = "";
        this.employeeId = "";
        this.employeeName = "";
        this.message = "";
        this.status = "PENDING";
    }

    // Private constructor for factory method
    private JobApplicationData(
            @NonNull String id,
            @NonNull String jobId,
            @NonNull String employeeId,
            @NonNull String employeeName,
            @NonNull String message
    ) {

        this.id = id;
        this.jobId = jobId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.message = message;
        this.status = "PENDING";
    }

    /**
     * Constructs a new `JobApplication` object.
     *
     * @param id         The ID of the job application in Firebase.
     * @param jobId      The ID of the job this application is for.
     * @param employeeId The ID of the employee user who applied.
     * @param message    The message attached to the job application.
     * @return A result representing if the job application was created successfully.
     */
    // Static factory method
    @Exclude
    public static Result<JobApplicationData> newJobApplication(
            @NonNull String id,
            @NonNull String jobId,
            @NonNull String employeeId,
            @NonNull String employeeName,
            @NonNull String message
    ) {

        if (id.isBlank()) {
            return Result.err(new IllegalArgumentException("Application ID cannot be empty."));
        }
        if (jobId.isBlank()) {
            return Result.err(new IllegalArgumentException("Job ID cannot be empty."));
        }
        if (employeeId.isBlank()) {
            return Result.err(new IllegalArgumentException("Employee ID cannot be empty."));
        }
        return Result.ok(new JobApplicationData(id, jobId, employeeId, employeeName, message));
    }

    // getters
    public @NonNull String getId() { return id; }
    public @NonNull String getJobId() { return jobId; }
    public @NonNull String getEmployeeId() { return employeeId; }
    public @NonNull String getEmployeeName() { return employeeName; }
    public @NonNull String getMessage() { return message; }
    public @NonNull String getStatus() { return status; }


    // methods implement default serialization behavior
    private void readObject(java.io.ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }

    private void writeObject(java.io.ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
    }
}
