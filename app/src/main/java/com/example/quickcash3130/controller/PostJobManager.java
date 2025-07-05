package com.example.quickcash3130.controller;

import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Models.JobData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PostJobManager {
    /**
     * interface defines callback used in postJob() method below
     */
    public interface Callback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method adds a new job posting to the Firebase
     * @param title the title for the job
     * @param description a description of the job
     * @param category the category of the job
     * @param duration the duration the job is offered
     * @param jobLatitude the latitude at which the job is located, or 0.0 if not given
     * @param jobLongitude the longitude at which the job is located, or 0.0 if not given
     * @param callback the callback that is called when the posting either succeeds or fails
     */
    public static void postJob(
        String title,
        String description,
        String category,
        String duration,
        double jobLatitude,
        double jobLongitude,
        String jobLocationName,
        Callback callback
    ) {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                if (user.getRole() != Role.EMPLOYER) {
                    callback.reject(new Exception("Must be an employer to post a job"));
                    return;
                }

                DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("jobs");
                String jobId = jobsRef.push().getKey();

                if (jobId == null) {
                    callback.reject(new Exception("Failed to generate job ID. Please try again."));
                    return;
                }

                String employerId = user.getId();
                JobData job;
                if (jobLatitude != 0.0 && jobLongitude != 0.0 && jobLocationName != null) {
                    // Create job with location data
                    job = new JobData(jobId, employerId, title, description, category, duration, jobLatitude, jobLongitude, jobLocationName);
                } else {
                    // Create job without location data
                    job = new JobData(jobId, employerId, title, description, category, duration);
                }

                jobsRef.child(jobId).setValue(job)
                    .addOnSuccessListener(_unused -> {
                        callback.resolve();
                    })
                    .addOnFailureListener(e -> {
                        callback.reject(new Exception("Failed to post job: " + e.getMessage()));
                    });
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });

        String employerId = FirebaseAuth.getInstance().getUid();
        if (employerId == null) {
            callback.reject(new Exception("User not signed in"));
        }


    }
}
