package com.example.quickcash3130;

import android.content.Intent;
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
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class FindJobsActivity extends AppCompatActivity {

    private EditText findJobsCategoryText;
    private EditText findJobsLocationText;
    private Button findJobsSubmitBtn;
    private RecyclerView recyclerView;
    private JobAdapter adapter;
    private List<JobData> jobList;
    private double userLatitude = 0.0; // TODO - get location
    private double userLongitude = 0.0;
    private static final double LOCATION_FILTER_MAX_DISTANCE = 20; // max distance is 10 km away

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
        findJobsLocationText = findViewById(R.id.findJobsLocationText);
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
            String category = findJobsCategoryText.getText().toString().trim();
            if (category.isBlank()) { category = null; }

            String location = findJobsLocationText.getText().toString().trim();
            if (location.isBlank()) { location = null; }

            loadJobs(category, location);
        });
    }

    /**
     * method loads jobs from the Firebase
     * @param category the category filter for the jobs, or null for no filtering
     * @param locationName the nearby location filter for the jobs, or null for no filtering
     */
    private void loadJobs(String category, String locationName) {
        LatLng fetchedLocation = null;
        if (locationName != null) {
            fetchedLocation = LocationConverterManager.getLocationLatLngFromName(this, locationName);
            if (fetchedLocation == null) {
                Toast.makeText(
                        FindJobsActivity.this,
                        String.format("Could not find location '%s'", locationName),
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
        }
        LatLng location = fetchedLocation;

        FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
            @Override
            public void resolve(List<JobData> jobs) {
                jobList.clear();
                for (JobData job : jobs) {
                    LatLng jobLatLng = job.latitude == 0.0 && job.longitude == 0.0
                        ? null
                        : new LatLng(job.latitude, job.longitude);

                    // if a category filter is given and this job does not match, do not show
                    boolean isCategoryOkay = category == null || job.category.equalsIgnoreCase(category);

                    // if a location filter is given and this job is further than the max distance, do not show
                    boolean isLocationOkay = location == null || (jobLatLng != null &&
                        LocationConverterManager.calculateDistance(jobLatLng, location) <= LOCATION_FILTER_MAX_DISTANCE);

                    if (isCategoryOkay && isLocationOkay) {
                        jobList.add(job);
                    }
                }

                // Sort jobs by distance if user location is available
//                if (userLatitude != 0.0 && userLongitude != 0.0) {
//                    Collections.sort(jobList, new Comparator<JobData>() {
//                        @Override
//                        public int compare(JobData job1, JobData job2) {
//                            float distance1 = calculateDistance(userLatitude, userLongitude, job1.latitude, job1.longitude);
//                            float distance2 = calculateDistance(userLatitude, userLongitude, job2.latitude, job2.longitude);
//                            return Float.compare(distance1, distance2);
//                        }
//                    });
//                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(FindJobsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
