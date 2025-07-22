package com.example.quickcash3130.controller.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.util.rusttype.Result; // Ensure this import is correct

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
        // Private constructor to prevent instantiation, as it's a utility class
    }

    // Callbacks might be defined here OR in FirebaseManager.
    // If they are only used by FirebaseManager's new instance methods,
    // they could solely reside in FirebaseManager.
    // If other classes might hypothetically use EditJobManager statically AND need these,
    // then keeping them here and also in FirebaseManager (or having FirebaseManager refer to them as EditJobManager.FetchJobsCallback) is fine.
    // For the current approach, if FirebaseManager defines them, these can potentially be removed from here
    // IF AND ONLY IF no other class directly calls EditJobManager.getJobsForCurrentEmployer and needs this specific interface definition.
    // To be safe and less coupled, it's often better if the component providing the async operation also defines its callback.
    // So, keeping them here is a robust choice. FirebaseManager can then choose to redefine them for its own API contract if preferred.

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
                                Result<JobData> maybeJob = JobData.newJobData(
                                        firebaseKey,
                                        jobEmployerId,
                                        title,
                                        description,
                                        category,
                                        duration,
                                        location
                                );

                                if (maybeJob.isOk()) {
                                    jobsList.add(maybeJob.unwrap());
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

                        if (maybeJob.isOk()) {
                            callback.onSuccess(maybeJob.unwrap());
                        } else {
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
