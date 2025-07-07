package com.example.quickcash3130.Core;

import androidx.annotation.NonNull;
import com.example.quickcash3130.Core.UserAttributes.ID;
import com.example.quickcash3130.Core.RustTypes.Result; // Assuming this is your Result class

public class JobApplication {
    public @NonNull String id;
    public @NonNull String jobId; // <-- ADD THIS FIELD
    public @NonNull ID employeeId;
    public @NonNull String message;
    // public long timestamp; // Optional: Consider adding for sorting
    public @NonNull String status;

    /**
     * Constructor method needed by firebase.
     * DO NOT USE!!
     * @see #newJobApplication
     */
    public JobApplication() {
        // Required by Firebase. Initialize to non-null defaults if possible,
        // though Firebase will overwrite them.
        this.id = "";
        this.jobId = ""; // <-- Initialize
        this.employeeId = new ID(""); // Or however your ID class handles default construction
        this.message = "";
        this.status = "PENDING";
    }

    // Private constructor for your factory method
    private JobApplication(@NonNull String id, @NonNull String jobId, @NonNull ID employeeId, @NonNull String message) {
        this.id = id;
        this.jobId = jobId; // <-- Initialize
        this.employeeId = employeeId;
        this.message = message;
    }

    /**
     * Constructs a new `JobApplication` object.
     * @param id The ID of the job application in Firebase.
     * @param jobId The ID of the job this application is for.
     * @param employeeId The ID of the employee user who applied.
     * @param message The message attached to the job application.
     * @return A result representing if the job application was created successfully.
     */
    // Static factory method
    public static Result<JobApplication> newJobApplication(@NonNull String id, @NonNull String jobId, @NonNull ID employeeId, @NonNull String message) {
        if (id.isEmpty()) {
            return Result.err(new IllegalArgumentException("Application ID cannot be empty."));
        }
        if (jobId.isEmpty()) {
            return Result.err(new IllegalArgumentException("Job ID cannot be empty."));
        }
        if (employeeId == null) { // Assuming getID_string() or similar
            return Result.err(new IllegalArgumentException("Employee ID cannot be empty or null."));
        }
        // Message can be empty if it's optional, adjust validation if it's required.
        // if (message.isEmpty()) {
        //     return Result.err(new IllegalArgumentException("Message cannot be empty."));
        // }
        return Result.ok(new JobApplication(id, jobId, employeeId, message));
    }

    // Getters and Setters for Firebase if your fields are not public
    // (Firebase can access public fields directly)
}