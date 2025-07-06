package com.example.quickcash3130.controller;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Models.JobData;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FindJobsManager {

    /**
     * interface defines callback used in findJobs() method below
     */
    public interface Callback {
        void resolve(List<JobData> jobs);
        void reject(Exception e);
    }

    /**
     * method finds all jobs from Firebase
     * @param callback the callback that is called after the jobs are successfully fetched, or fails
     */
    public static void findJobs(Callback callback) {
        Query jobsRef = FirebaseDatabase.getInstance().getReference("jobs");

        jobsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<JobData> jobs = new ArrayList<>();

                for (DataSnapshot jobSnap : snapshot.getChildren()) {
                    JobData job = jobSnap.getValue(JobData.class);
                    if (job != null) {
                        jobs.add(job);
                    }
                    Log.d("AA", "" + job.latitude);
                }
                callback.resolve(jobs);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.reject(new Exception("Error getting jobs"));
            }
        });
    }
}
