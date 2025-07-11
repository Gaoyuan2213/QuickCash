package com.example.quickcash3130.controller.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.util.rusttype.Result;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class EditJobManager {

    private EditJobManager() {

    }

    public interface FetchJobsCallback {
        void onSuccess(List<JobData> jobs);
        void onFailure(Exception e);
    }

    public interface FetchJobDetailsCallback {
        void onSuccess(JobData job);
        void onFailure(Exception e);
    }

    public interface UpdateJobCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public static void getJobsForCurrentEmployer(FetchJobsCallback callback) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            callback.onFailure(new Exception("User not logged in."));
            return;
        }
        String currentEmployerId = currentUser.getUid();

        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("jobs");
        jobsRef.orderByChild("employerId").equalTo(currentEmployerId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<JobData> jobsList = new ArrayList<>();
                        for (DataSnapshot jobSnapshot : snapshot.getChildren()) {
                            String firebaseKey = jobSnapshot.getKey();
                            String title = jobSnapshot.child("title").getValue(String.class);
                            String description = jobSnapshot.child("description").getValue(String.class);
                            String category = jobSnapshot.child("category").getValue(String.class);
                            String duration = jobSnapshot.child("duration").getValue(String.class);
                            String jobEmployerId = jobSnapshot.child("employerId").getValue(String.class);
                            @Nullable LocationData location = jobSnapshot.child("location").getValue(LocationData.class);

                            if (firebaseKey != null && jobEmployerId != null) {
                                // JobData.newJobData returns Result<JobData> as per your JobData class
                                Result<JobData> maybeJob = JobData.newJobData(
                                        firebaseKey,
                                        jobEmployerId,
                                        title,
                                        description,
                                        category,
                                        duration,
                                        location
                                );

                                if (maybeJob.isOk()) { // Using isOk() from your Result class
                                    jobsList.add(maybeJob.unwrap()); // Using unwrap() from your Result class
                                } else {
                                    System.err.println("Skipping job due to creation error: " + firebaseKey + " - " + (maybeJob.getError() != null ? maybeJob.getError().getMessage() : "Unknown error"));
                                }
                            } else {
                                System.err.println("Skipping job due to missing key or employerId: " + firebaseKey);
                            }
                        }
                        callback.onSuccess(jobsList);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure(error.toException());
                    }
                });
    }

    public static void getJobDetails(String jobIdToFetch, FetchJobDetailsCallback callback) {
        if (jobIdToFetch == null || jobIdToFetch.isEmpty()) {
            callback.onFailure(new Exception("Job ID cannot be null or empty."));
            return;
        }
        DatabaseReference jobRef = FirebaseDatabase.getInstance().getReference("jobs").child(jobIdToFetch);
        jobRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String firebaseKey = snapshot.getKey();
                    String title = snapshot.child("title").getValue(String.class);
                    String description = snapshot.child("description").getValue(String.class);
                    String category = snapshot.child("category").getValue(String.class);
                    String duration = snapshot.child("duration").getValue(String.class);
                    String employerId = snapshot.child("employerId").getValue(String.class);
                    @Nullable LocationData location = snapshot.child("location").getValue(LocationData.class);

                    if (firebaseKey != null && employerId != null) {
                        Result<JobData> maybeJob = JobData.newJobData(
                                firebaseKey,
                                employerId,
                                title,
                                description,
                                category,
                                duration,
                                location
                        );

                        if (maybeJob.isOk()) { // Using isOk()
                            callback.onSuccess(maybeJob.unwrap()); // Using unwrap()
                        } else {
                            // Using getError() from your Result class
                            callback.onFailure(maybeJob.getError() != null ? maybeJob.getError() : new Exception("Failed to create JobData for job ID: " + jobIdToFetch));
                        }
                    } else {
                        callback.onFailure(new Exception("Essential job data (key or employerId) missing from snapshot for job: " + jobIdToFetch));
                    }
                } else {
                    callback.onFailure(new Exception("Job not found with ID: " + jobIdToFetch));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(error.toException());
            }
        });
    }

    // updateJob method remains the same as it does not directly use JobData.newJobData()
    public static void updateJob(String jobIdToUpdate, Map<String, Object> updatedJobDataMap, String originalEmployerId, UpdateJobCallback callback) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            callback.onFailure(new Exception("User not logged in. Cannot update job."));
            return;
        }

        if (!currentUser.getUid().equals(originalEmployerId)) {
            callback.onFailure(new Exception("User is not authorized to update this job."));
            return;
        }

        if (jobIdToUpdate == null || jobIdToUpdate.isEmpty()) {
            callback.onFailure(new Exception("Job ID is invalid for update."));
            return;
        }

        DatabaseReference jobRef = FirebaseDatabase.getInstance().getReference("jobs").child(jobIdToUpdate);

        jobRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    callback.onFailure(new Exception("Job to update (ID: " + jobIdToUpdate + ") does not exist."));
                    return;
                }
                String dbEmployerId = snapshot.child("employerId").getValue(String.class);
                if (dbEmployerId == null || !originalEmployerId.equals(dbEmployerId)) {
                    callback.onFailure(new Exception("Job ownership mismatch or owner ID missing in DB. Update aborted for job ID: " + jobIdToUpdate));
                    return;
                }

                jobRef.updateChildren(updatedJobDataMap)
                        .addOnSuccessListener(aVoid -> callback.onSuccess())
                        .addOnFailureListener(e -> callback.onFailure(new Exception("Firebase update failed for job ID: " + jobIdToUpdate, e)));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onFailure(new Exception("Firebase read cancelled before update for job ID: " + jobIdToUpdate, error.toException()));
            }
        });
    }
}
