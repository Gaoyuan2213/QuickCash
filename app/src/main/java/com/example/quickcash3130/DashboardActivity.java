package com.example.quickcash3130;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Adapter.JobAdapter;
import com.example.quickcash3130.Core.LocationData;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.FindJobsManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.UserManager;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.util.JobDistanceSortKey;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * This activity is the main dashboard that gets displayed after a user login.
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView roleTextView;
    private TextView welcomeTextView;
    private TextView locationTextView;
    private Button settingsBtn;
    private LinearLayout suggestedJobsContainer;
    private TextView suggestedJobsStatus;
    private RecyclerView suggestedJobsRecyclerView;
    private Button jobSearchBtn;
    private Button jobPostBtn;
    private Button myJobsBtn;

    private JobAdapter suggestedJobAdapter;
    private List<JobData> nearbyJobList;

    final String TAG = "DASHBOARD";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        getViewElements();
        initSettingsBtn();
        initJobSearchBtn();
        initJobPostBtn();
        initMyJobsBtn();

        requestLocationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadUserInfo(); // reload the user info every time the page is returned to
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocationPermissionManager.getInstance(this).removeListener(getLocationListener);
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        roleTextView = findViewById(R.id.roleTextView);
        welcomeTextView = findViewById(R.id.welcomeTextView);
        locationTextView = findViewById(R.id.locationTextView);
        settingsBtn = findViewById(R.id.settingsBtn);
        suggestedJobsContainer = findViewById(R.id.suggestedJobsContainer);
        suggestedJobsStatus = findViewById(R.id.suggestedJobsStatus);
        jobSearchBtn = findViewById(R.id.findJobBtn);
        jobPostBtn = findViewById(R.id.postJobBtn);
        myJobsBtn = findViewById(R.id.myJobs);

        suggestedJobsRecyclerView = findViewById(R.id.suggestedJobsRecyclerView);
        suggestedJobsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        nearbyJobList = new ArrayList<>();
        //the suggested jobs are only shown if the user is an employee, so okay to assume here
        suggestedJobAdapter = new JobAdapter(nearbyJobList, this, Role.EMPLOYEE);
        suggestedJobsRecyclerView.setAdapter(suggestedJobAdapter);
    }

    /**
     * method loads the user role and username from the database to the screen
     */
    private void loadUserInfo() {
        Log.d("TEST", "I am resuming");
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                String username = user.getUsername();
                String role = user.getRole().toString();

                welcomeTextView = findViewById(R.id.welcomeTextView);
                welcomeTextView.setText("Welcome, " + username + "!");

                roleTextView = findViewById(R.id.roleTextView);
                roleTextView.setText("Your role is: " + role);

                if (role.equals("EMPLOYER")) {
                    // show employer-specific UI
                    suggestedJobsContainer.setVisibility(View.GONE);
                    jobSearchBtn.setVisibility(View.GONE);
                    jobPostBtn.setVisibility(View.VISIBLE);
                    myJobsBtn.setVisibility(View.VISIBLE);

                } else if (role.equals("EMPLOYEE")) {
                    // show employee-specific UI
                    suggestedJobsContainer.setVisibility(View.VISIBLE);
                    jobSearchBtn.setVisibility(View.VISIBLE);
                    jobPostBtn.setVisibility(View.GONE);
                    myJobsBtn.setVisibility(View.GONE);
                }
            }

            @Override
            public void reject(Exception e) {
                // if the user is not logged in, do not allow them on this page, redirect to login page
                Toast.makeText(DashboardActivity.this, "Not logged in, redirecting", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        getCurrentLocation();
    }

    /**
     * method initializes the settings button to redirect to the settings page on click
     */
    private void initSettingsBtn() {
        settingsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    /**
     * method initializes the job search button to redirect to job search page on click
     */
    private void initJobSearchBtn() {
        jobSearchBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, FindJobsActivity.class);
            startActivity(intent);
        });
    }

    /**
     * method initializes the job search button to redirect to job search page on click
     */
    private void initJobPostBtn() {
        jobPostBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, PostJobActivity.class);
            startActivity(intent);
        });
    }

    /**
     * method initializes the my jobs button to redirect to the employer postings page on click
     */
    private void initMyJobsBtn() {
        myJobsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, EmployerPostings.class);
            startActivity(intent);
        });
    }

    /**
     * method updates the suggested jobs based on closest distance to a given location
     */
    private void updateSuggestedJobs(LatLng latLng) {
        FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
            @Override
            public void resolve(List<JobData> jobs) {
                // sort the jobs by their distance
                jobs = jobs.stream()
                        .filter(job -> job.getLatLng() != null)
                        .collect(Collectors.toList());
                JobDistanceSortKey.sort(jobs, latLng);

                nearbyJobList.clear();
                // get the nearest 3 elements, or all jobs if there are less, and pass them to the adapter
                for (int i = 0; i < 3 && i < jobs.size(); i++) {
                    nearbyJobList.add(jobs.get(i));
                }

                // notify the adapter to update the location and list
                suggestedJobAdapter.setUserLatLng(latLng);
                suggestedJobAdapter.notifyDataSetChanged();

                // if no jobs are found nearby, notify the user through the status message
                if (nearbyJobList.isEmpty()) {
                    suggestedJobsStatus.setVisibility(View.VISIBLE);
                    suggestedJobsStatus.setText("No jobs nearby");

                // if there are jobs found nearby, the status message is no longer needed
                } else {
                    suggestedJobsStatus.setVisibility(View.GONE);
                }
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(DashboardActivity.this, "Failed to get suggested jobs", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * method sets up the permission request launcher, handling when the user
     *    accepts or rejects the permission
     */
    private void requestLocationPermission() {
        LocationPermissionManager.getInstance(this).requestPermission(this, new LocationPermissionManager.PermissionCallback() {
            @Override
            public void resolve() {
                Toast.makeText(
                    DashboardActivity.this,
                    "Location permission successfully accepted!",
                    Toast.LENGTH_SHORT
                ).show();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(
                    DashboardActivity.this,
                    "Location permission rejected, some features will be inaccessible",
                    Toast.LENGTH_SHORT
                ).show();
                locationTextView.setText("📍 Location permission rejected, some features will be inaccessible");
                suggestedJobsStatus.setVisibility(View.VISIBLE);
                suggestedJobsStatus.setText("Location permission is needed to see nearby job suggestions");
            }
        });
    }

    /**
     * method gets the current location and sets the location text to the appropriate text based on
     *    if the location was successfully detected
     */
    private void getCurrentLocation() {
        LocationPermissionManager.getInstance(this).getLocation(getLocationListener);
    }

    /**
     * the listener that is called every time the location is updated, if permissed
     */
    private final LocationPermissionManager.Listener getLocationListener = new LocationPermissionManager.Listener() {
        @Override
        public void invoke(@NonNull LocationData locationData) {
            locationTextView.setText("📍 " + locationData.getName());
            updateSuggestedJobs(locationData.getLatLng());
        }
    };
}