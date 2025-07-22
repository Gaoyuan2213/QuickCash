package com.example.quickcash3130.controller.firebase;

import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.util.rusttype.Result;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.JobData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * utility class defines method to post job posting
 */
public final class PostJobManager {

    // instance cannot be initialized, utility class
    private PostJobManager() { }

    /**
     * interface defines callback used in postJob() method below
     */
    public interface Callback {
        void resolve(JobData job);
        void reject(Exception e);
    }

    /**
     * method adds a new job posting to the Firebase
     * @param title the title for the job
     * @param description a description of the job
     * @param category the category of the job
     * @param duration the duration the job is offered
     * @param location the location at which the job is located, or null if not given
     * @param callback the callback that is called when the posting either succeeds or fails
     */
    public static void postJob(
        String title,
        String description,
        String category,
        String duration,
        LocationData location,
        Callback callback
    ) {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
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
                Result<JobData> maybeJob = JobData.newJobData(jobId, employerId, title, description, category, duration, location);
                if (maybeJob.isError()) {
                    callback.reject(maybeJob.getError());
                    return;
                }
                JobData job = maybeJob.unwrap();

                jobsRef.child(jobId).setValue(job)
                    .addOnSuccessListener(unused -> {
                        callback.resolve(job);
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
