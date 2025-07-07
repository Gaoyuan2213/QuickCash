package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Adapter.JobAdapter;
import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.FindJobsManager;
import com.example.quickcash3130.controller.UserManager;
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;


public class FindJobsActivity extends AppCompatActivity {

    private EditText findJobsCategoryText;
    private EditText findJobsLocationText;
    private EditText findJobsKeywordsText;
    private Button findJobsSubmitBtn;
    private Button findJobsUseYourLocationBtn;
    private TextView findJobsCountDesc;
    private RecyclerView recyclerView;
    private JobAdapter adapter;
    private List<JobData> jobList;
    private LatLng userLatLng; // the location of the user most recently detected, used for sorting
    private String userLocationName; // the name of the user's location, used for 'use your location' button
    private boolean hasConductedSearch = false; // when false, no jobs nor job count message should appear
    private static final double LOCATION_FILTER_MAX_DISTANCE = 20; // max distance is 10 km away

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_jobs);

        getViewElements();
        initFindJobsSubmitBtn();
        initFindJobsUseYourLocationBtn();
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

        // detect the user's location
        LocationPermissionManager.getInstance(this).getLocation(getLocationListener);
    }

    @Override
    protected void onPause() {
        super.onPause();

        // remove the listener for detecting the user's location, clean up
        LocationPermissionManager.getInstance(this).removeListener(getLocationListener);
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        findJobsCategoryText = findViewById(R.id.findJobsCategoryText);
        findJobsLocationText = findViewById(R.id.findJobsLocationText);
        findJobsKeywordsText = findViewById(R.id.findJobsKeywordsText);
        findJobsSubmitBtn = findViewById(R.id.findJobsSubmitBtn);
        findJobsUseYourLocationBtn = findViewById(R.id.findJobsUseYourLocationBtn);
        findJobsCountDesc = findViewById(R.id.findJobsCountDesc);

        recyclerView = findViewById(R.id.jobRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        jobList = new ArrayList<>();

        adapter = new JobAdapter(jobList, this, userLatLng);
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

            String keywordsString = findJobsKeywordsText.getText().toString().trim();
            String[] keywords = keywordsString.split("\\s+");

            loadJobs(category, location, keywords);
        });
    }

    /**
     * method initializes the find jobs use your location button to fill location filter with
     *    current location on click, or inform the user that the location could not be fetched
     */
    private void initFindJobsUseYourLocationBtn() {
        findJobsUseYourLocationBtn.setOnClickListener(v -> {
            if (userLocationName == null) {
                Toast.makeText(FindJobsActivity.this, "Could not get location", Toast.LENGTH_SHORT).show();
                return;
            }

            findJobsLocationText.setText(userLocationName);
        });
    }

    /**
     * method loads jobs from the Firebase
     * @param category the category filter for the jobs, or null for no filtering
     * @param locationName the nearby location filter for the jobs, or null for no filtering
     * @param keywords a list of the keywords that must be in the job description, or empty for no filtering
     */
    private void loadJobs(String category, String locationName, String[] keywords) {
        LatLng location = getLocationLatLng(locationName);

        // if the location name is given but the location coordinates could not be found,
        //    the user-entered location is wrong and the filtering cannot be done. Terminate the search
        if (locationName != null && location == null) { return; }

        FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
            @Override
            public void resolve(List<JobData> jobs) {
                jobList.clear();
                for (JobData job : jobs) {
                    LatLng jobLatLng = job.getLatLng();

                    // if a category filter is given and this job does not match, do not show
                    boolean isCategoryFiltered = category != null && !job.category.equalsIgnoreCase(category);

                    // if a location filter is given, and this job is further than the max distance or does not have a location, do not show
                    boolean isLocationFiltered = location != null && (jobLatLng == null ||
                            LocationConverterManager.calculateDistance(jobLatLng, location) > LOCATION_FILTER_MAX_DISTANCE);

                    // if a keywords filter is given and any keyword is not in the job description, do not show
                    boolean isKeywordsFiltered = Arrays.stream(keywords).anyMatch(
                        keyword -> !job.description.toLowerCase().contains(keyword)
                    );

                    // if none of the above filtered out this job, show the job
                    if (!isCategoryFiltered && !isLocationFiltered && !isKeywordsFiltered) {
                        jobList.add(job);
                    }
                }

                // update the job list
                if (location == null) {
                    // if a location filter is not given, sort by the user's location if accessible
                    updateJobList(userLatLng);
                } else {
                    // if a location filter is given, sort by this location
                    updateJobList(location);
                }

                hasConductedSearch = true; // search was successful, so set flag to true
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(FindJobsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * method gets a location's latitude-longitude coordinate from its name, or null if not found
     * it also informs the user if the location could not be found, via toast message
     * @param locationName the name of the location
     * @return the lat-lng coords, or null if the location is not given or could not be found
     */
    private LatLng getLocationLatLng(String locationName) {
        if (locationName == null) { return null; }

        LatLng latLng = LocationConverterManager.getLocationLatLngFromName(this, locationName);
        if (latLng == null) {
            Toast.makeText(
                    FindJobsActivity.this,
                    String.format("Could not find location '%s'", locationName),
                    Toast.LENGTH_SHORT
            ).show();
            return null;
        }

        return latLng;
    }


    /**
     * class defines the key that is used to sort the jobs by distance, caching the expensive
     *    distance calculation to try improving performance
     */
    private static class JobDistanceSortKey {
        public JobData job;
        public double distance;

        public JobDistanceSortKey(JobData job, double distance) {
            this.job = job;
            this.distance = distance;
        }
    }

    /**
     * method sorts the job list, updates the job count message, and sends a signal to the adapter to update the jobs
     * intended to be called every time the job list changes, or the user's location changes and requires resorting
     * @param latLng the location to use as the origin, and sort the jobs based on distance to
     */
    private void updateJobList(LatLng latLng) {
        // if the location is null, no sorting can be done
        if (latLng != null) {
            // since calculating distance is expensive, cache these computations
            ArrayList<JobDistanceSortKey> jobsDistanceSortKeys = new ArrayList<>(jobList.size());
            for (JobData job : jobList) {
                LatLng jobLatLng = job.getLatLng();
                double distance = jobLatLng == null
                        ? Double.POSITIVE_INFINITY
                        : LocationConverterManager.calculateDistance(jobLatLng, latLng);
                jobsDistanceSortKeys.add(new JobDistanceSortKey(job, distance));
            }

            jobsDistanceSortKeys.sort(Comparator.comparingDouble(o -> o.distance));

            for (int i = 0; i < jobList.size(); i++) {
                jobList.set(i, jobsDistanceSortKeys.get(i).job);
            }
        }

        // update the job count message
        updateJobCountDesc();

        // update the recycler view to reflect this new sorting
        adapter.notifyDataSetChanged();
    }

    /**
     * method updates the message showing the number of jobs that matched the search
     */
    private void updateJobCountDesc() {
        int jobCount = jobList.size();
        String jobCountMessage;
        if (jobCount == 0) {
            jobCountMessage = "No jobs matched your search";
        } else if (jobCount == 1) {
            jobCountMessage = "1 job matched your search";
        } else {
            jobCountMessage = String.format("%d jobs matched your search", jobCount);
        }
        findJobsCountDesc.setText(jobCountMessage);
    }

    /**
     * the listener for getting the location
     */
    private final LocationPermissionManager.Listener getLocationListener = locationData -> {
        this.userLatLng = new LatLng(locationData.getLatitude(), locationData.getLongitude());
        this.userLocationName = locationData.getName();
        adapter.setUserLatLng(userLatLng);
        // only update the job list if the user has already done a search
        if (hasConductedSearch) {
            updateJobList(userLatLng);
        }
    };
}
