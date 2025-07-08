package com.example.quickcash3130.controller;

import com.example.quickcash3130.Core.JobApplication;
import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.User;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


/**
 * utility class provides method to apply for job
 */
public final class ApplyForJobManager {

    // instance cannot be initialized, utility class
    private ApplyForJobManager() { }

    /**
     * interface defines callback used in applyForJob() method below
     */
    public interface Callback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method adds an application for a job to the Firebase
     * @param jobId the ID of the job to apply to
     * @param message the message that is sent to the employer alongside the application
     * @param callback the callback that is called when application submission either succeeds or fails
     */
    public static void applyForJob(String jobId, String message, Callback callback) {
        DatabaseReference applicationsRef = FirebaseDatabase.getInstance().getReference("job_applications");
        String applicationId = applicationsRef.push().getKey();
        if (applicationId == null) {
            callback.reject(new Exception("Failed to generate application key, please try again"));
            return;
        }

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                Result<JobApplication> maybeApplication =
                        JobApplication.newJobApplication(applicationId, jobId, user.getId(), user.getUsername(), message);
                if (maybeApplication.isError()) {
                    callback.reject(maybeApplication.getError());
                    return;
                }
                JobApplication application = maybeApplication.unwrap();

                applicationsRef.child(applicationId).setValue(application)
                        .addOnSuccessListener(x -> callback.resolve())
                        .addOnFailureListener(callback::reject);
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });
    }
}
