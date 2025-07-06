package com.example.quickcash3130;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Adapter.JobAdapter;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.FindJobsManager;
import com.example.quickcash3130.controller.UserManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class FindJobsActivity extends AppCompatActivity {

    private EditText findJobsCategoryText;
    private Button findJobsSubmitBtn;
    private RecyclerView recyclerView;
    private JobAdapter adapter;
    private List<JobData> jobList;
    private double userLatitude = 0.0; // TODO - get location
    private double userLongitude = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_jobs);

        getViewElements();
        initFindJobsSubmitBtn();
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                if (user.getRole() == Role.EMPLOYER) {
                    Toast.makeText(FindJobsActivity.this, "Employers cannot search for jobs", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(FindJobsActivity.this, DashboardActivity.class);
                    startActivity(intent);
                }
            }

            @Override
            public void reject(Exception e) {
                if (FirebaseManager.getInstance().isLoggedIn()) {
                    Toast.makeText(FindJobsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(FindJobsActivity.this, DashboardActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(FindJobsActivity.this, "Not logged in", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(FindJobsActivity.this, MainActivity.class);
                    startActivity(intent);
                }
            }
        });
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        findJobsCategoryText = findViewById(R.id.findJobsCategoryText);
        findJobsSubmitBtn = findViewById(R.id.findJobsSubmitBtn);

        recyclerView = findViewById(R.id.jobRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        jobList = new ArrayList<>();

        adapter = new JobAdapter(jobList, this, userLatitude, userLongitude);
        recyclerView.setAdapter(adapter);
    }

    /**
     * method initializes the find jobs submit button to conduct the search on click
     */
    private void initFindJobsSubmitBtn() {
        findJobsSubmitBtn.setOnClickListener(v -> {
            String category = findJobsCategoryText.getText().toString();
            if (category.isBlank()) { category = null; }
            loadJobs(category);
        });
    }

    /**
     * method loads jobs from the Firebase
     * @param category the category filter for the jobs, or null for no filtering
     */
    private void loadJobs(String category) {
        FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
            @Override
            public void resolve(List<JobData> jobs) {
                jobList.clear();
                for (JobData job : jobs) {
                    // if a category filter is given and this job does not match, do not show
                    if (category != null && !job.category.equalsIgnoreCase(category)) {
                        continue;
                    }

                    jobList.add(job);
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
            public void reject(Exception e) {
                Toast.makeText(FindJobsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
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
