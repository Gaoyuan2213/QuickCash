package com.example.quickcash3130;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.UserManager;
import com.example.quickcash3130.Core.User;
import com.google.android.gms.location.LocationServices;

import java.io.IOException;
import java.util.List;
import java.util.Locale;


public class DashboardActivity extends AppCompatActivity {

    private TextView roleTextView;
    private TextView welcomeTextView;
    private TextView locationTextView;
    private Button settingsBtn;
    private Button jobSearchBtn;
    private Button jobPostBtn;
    private Button myJobsBtn;
    private FusedLocationProviderClient fusedLocationClient;

    final String TAG = "DASHBOARD";
    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        getViewElements();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                    Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                    if (fineLocationGranted != null && fineLocationGranted) {
                        getCurrentLocation();
                    } else if (coarseLocationGranted != null && coarseLocationGranted) {
                        getCurrentLocation();
                    } else {
                        locationTextView.setText("📍 Location permission needed to find nearby jobs");
                    }
                }
        );

        initSettingsBtn();
        initJobSearchBtn();
        initJobPostBtn();
        initMyJobsBtn();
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

        requestLocationPermission();
    }

    /**
     * method initializes the settings button to redirect to the settings page on click
     */
    private void initSettingsBtn() {
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * method initializes the job search button to redirect to job search page on click
     */
    private void initJobSearchBtn() {
        jobSearchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, FindJobsActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * method initializes the job search button to redirect to job search page on click
     */
    private void initJobPostBtn() {
        jobPostBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, PostJobActivity.class);
                startActivity(intent);
            }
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


    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        // Convert coordinates to readable address
                        String locationText = getReadableLocation(latitude, longitude);
                        locationTextView.setText("📍 " + locationText);
                        Log.d(TAG, "Location detected: " + latitude + ", " + longitude);
                    } else {
                        locationTextView.setText("📍 Unable to detect location - jobs will show without distance");
                        Log.w(TAG, "Location is null");
                    }
                })
                .addOnFailureListener(this, e -> {
                    locationTextView.setText("📍 Location detection failed - jobs will show without distance");
                    Log.e(TAG, "Failed to get location", e);
                });
    }

    private String getReadableLocation(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);

                // Try to get a meaningful location string
                String locality = address.getLocality(); // City
                String subLocality = address.getSubLocality(); // Neighborhood
                String thoroughfare = address.getThoroughfare(); // Street name
                String adminArea = address.getAdminArea(); // State/Province

                // Build location string with available components
                if (thoroughfare != null && !thoroughfare.isEmpty()) {
                    if (locality != null && !locality.isEmpty()) {
                        return thoroughfare + ", " + locality;
                    }
                    return thoroughfare;
                } else if (subLocality != null && !subLocality.isEmpty()) {
                    if (locality != null && !locality.isEmpty()) {
                        return subLocality + ", " + locality;
                    }
                    return subLocality;
                } else if (locality != null && !locality.isEmpty()) {
                    if (adminArea != null && !adminArea.isEmpty()) {
                        return locality + ", " + adminArea;
                    }
                    return locality;
                } else if (adminArea != null && !adminArea.isEmpty()) {
                    return adminArea;
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder error: " + e.getMessage());
        }

        // Fallback to coordinates if geocoding fails
        return String.format("Location detected (%.4f, %.4f)", latitude, longitude);
    }

}
