package com.example.quickcash3130.controller;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.JobApplication;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class GetJobApplicationsManager {
    /**
     * interface defines callback used in getEmployeeJobApplications() method below
     */
    public interface EmployeeCallback {
        void resolve(List<JobApplication> applications);
        void reject(Exception e);
    }

    /**
     * method gets all job applications that the user has applied for, if they are an employee
     * @param callback the callback that is called when the fetch either succeeds or fails
     */
    public static void getEmployeeJobApplications(EmployeeCallback callback) {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                if (user.getRole() != Role.EMPLOYEE) {
                    callback.reject(new Exception("Must be employee"));
                    return;
                }

                Query applicationsRef = FirebaseDatabase.getInstance()
                        .getReference("job_applications")
                        .orderByChild("employeeId")
                        .equalTo(user.getId());

                applicationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        // get all non-null applications in the snapshot
                        List<JobApplication> applications = new ArrayList<>();
                        for (DataSnapshot applicationSnap : snapshot.getChildren()) {
                            JobApplication application = applicationSnap.getValue(JobApplication.class);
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
     * interface defines callback used in getJobJobApplications() method below
     */
    public interface JobCallback {
        void resolve(List<JobApplication> applications);
        void reject(Exception e);
    }

    /**
     * method gets all job applications for the given job
     * @param jobId the ID of the job to fetch the applications for
     * @param callback the callback that is called when the fetch either succeeds or fails
     */
    public static void getJobJobApplications(String jobId, EmployeeCallback callback) {
        Query applicationsRef = FirebaseDatabase.getInstance()
                .getReference("job_applications")
                .orderByChild("jobId")
                .equalTo(jobId);

        applicationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // get all non-null applications in the snapshot
                List<JobApplication> applications = new ArrayList<>();
                for (DataSnapshot applicationSnap : snapshot.getChildren()) {
                    JobApplication application = applicationSnap.getValue(JobApplication.class);
                    Log.d("AAA", application.getJobId());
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
}
