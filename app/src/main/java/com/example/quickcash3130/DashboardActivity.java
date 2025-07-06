package com.example.quickcash3130;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.UserManager;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.controller.location.LocationPermissionException;


public class DashboardActivity extends AppCompatActivity {

    private TextView roleTextView;
    private TextView welcomeTextView;
    private TextView locationTextView;
    private Button settingsBtn;
    private Button jobSearchBtn;
    private Button jobPostBtn;
    private Button myJobsBtn;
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

        // if the user is not logged in, do not allow them on this page, redirect to login page
        if (!FirebaseManager.getInstance().isLoggedIn()) {
            Toast.makeText(DashboardActivity.this, "Not logged in, redirecting", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            startActivity(intent);
            return;
        }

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
        jobSearchBtn = findViewById(R.id.findJobBtn);
        jobPostBtn = findViewById(R.id.postJobBtn);
        myJobsBtn = findViewById(R.id.myJobs);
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
                    jobSearchBtn.setVisibility(View.GONE);
                    jobPostBtn.setVisibility(View.VISIBLE);
                    myJobsBtn.setVisibility(View.VISIBLE);
                } else if (role.equals("EMPLOYEE")) {
                    // show employee-specific UI
                    jobSearchBtn.setVisibility(View.VISIBLE);
                    jobPostBtn.setVisibility(View.GONE);
                    myJobsBtn.setVisibility(View.GONE);
                }
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(DashboardActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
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
    private LocationPermissionManager.Listener getLocationListener = new LocationPermissionManager.Listener() {
        @Override
        public void invoke(@NonNull Location location, String locationName) {
            locationTextView.setText("📍 " + locationName);
        }
    };
}