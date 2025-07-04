package com.example.quickcash3130;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Adapter.JobAdapter;
import com.example.quickcash3130.Models.JobData;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class FindJobsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private JobAdapter adapter;
    private List<JobData> jobList;
    private double userLatitude;
    private double userLongitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_jobs);

        recyclerView = findViewById(R.id.jobRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        jobList = new ArrayList<>();

        // Get user location from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
        userLatitude = prefs.getFloat("user_latitude", 0.0f);
        userLongitude = prefs.getFloat("user_longitude", 0.0f);

        adapter = new JobAdapter(jobList, this, userLatitude, userLongitude);
        recyclerView.setAdapter(adapter);

        loadJobsFromFirebase();
    }

    private void loadJobsFromFirebase() {
        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("jobs");

        jobsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                jobList.clear();
                for (DataSnapshot jobSnap : snapshot.getChildren()) {
                    JobData job = jobSnap.getValue(JobData.class);
                    if (job != null) {
                        jobList.add(job);
                    }
                }

                // Sort jobs by distance if user location is available
                if (userLatitude != 0.0 && userLongitude != 0.0) {
                    Collections.sort(jobList, new Comparator<JobData>() {
                        @Override
                        public int compare(JobData job1, JobData job2) {
                            float distance1 = calculateDistance(userLatitude, userLongitude, job1.latitude, job1.longitude);
                            float distance2 = calculateDistance(userLatitude, userLongitude, job2.latitude, job2.longitude);
                            return Float.compare(distance1, distance2);
                        }
                    });
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FindJobsActivity.this, "Error loading jobs", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private float calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        Location location1 = new Location("");
        location1.setLatitude(lat1);
        location1.setLongitude(lon1);

        Location location2 = new Location("");
        location2.setLatitude(lat2);
        location2.setLongitude(lon2);

        return location1.distanceTo(location2) / 1000; // Convert to kilometers
    }
}
