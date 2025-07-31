package com.example.quickcash3130.controller.firebase;

import androidx.annotation.NonNull;

import com.example.quickcash3130.model.ApplicationStatus;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * utility class defines methods to get and update job applications
 */
public final class JobApplicationsManager {

    private static final String JOB_APPLICATION_REFERENCE_NAME = "job_applications";

    // instance cannot be initialized, utility class
    private JobApplicationsManager() { }


    /**
     * interface defines callback used in get methods below
     */
    public interface GetCallback {
        void resolve(List<JobApplicationData> applications);
        void reject(Exception e);
    }

    /**
     * method gets all job applications that the user has applied for, if they are an employee
     * @param callback the callback that is called when the fetch either succeeds or fails
     */
    public static void getEmployeeJobApplications(GetCallback callback) {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() != Role.EMPLOYEE) {
                    callback.reject(new Exception("Must be employee"));
                    return;
                }

                Query applicationsRef = FirebaseDatabase.getInstance()
                        .getReference(JOB_APPLICATION_REFERENCE_NAME)
                        .orderByChild("employeeId")
                        .equalTo(user.getId());

                applicationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        // get all non-null applications in the snapshot
                        List<JobApplicationData> applications = new ArrayList<>();
                        for (DataSnapshot applicationSnap : snapshot.getChildren()) {
                            JobApplicationData application = applicationSnap.getValue(JobApplicationData.class);
                            if (application != null) {
                                applications.add(application);
                            }
                        }
                        callback.resolve(applications);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.reject(new Exception("Error getting applications"));
                    }
                });
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });
    }

    /**
     * method gets all job applications for the given job
     * @param jobId the ID of the job to fetch the applications for
     * @param callback the callback that is called when the fetch either succeeds or fails
     */
    public static void getJobJobApplications(String jobId, GetCallback callback) {
        Query applicationsRef = FirebaseDatabase.getInstance()
                .getReference(JOB_APPLICATION_REFERENCE_NAME)
                .orderByChild("jobId")
                .equalTo(jobId);

        applicationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // get all non-null applications in the snapshot
                List<JobApplicationData> applications = new ArrayList<>();
                for (DataSnapshot applicationSnap : snapshot.getChildren()) {
                    JobApplicationData application = applicationSnap.getValue(JobApplicationData.class);
                    // if (application != null && application.getStatus().equals("PENDING")) {
                    if (application != null) { // we want all the applications and will handle if they're not pending elsewhere.
                        applications.add(application);
                    }
                }
                callback.resolve(applications);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.reject(new Exception("Error getting applications"));
            }
        });
    }


    /**
     * interface defines callback used in set method below
     */
    public interface SetCallback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method sets the status of the given application to the given status
     * @param applicationId the ID of the application to update
     * @param status the new status of the application
     * @param callback the callback that is called when the set either succeeds or fails
     */
    public static void setApplicationStatus(String applicationId, ApplicationStatus status, SetCallback callback) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference(JOB_APPLICATION_REFERENCE_NAME)
                .child(applicationId)
                .child("status");

        ref.setValue(status)
            .addOnSuccessListener(unused -> callback.resolve())
            .addOnFailureListener(callback::reject);
    }
}