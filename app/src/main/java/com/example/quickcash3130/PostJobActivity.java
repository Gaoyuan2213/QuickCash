package com.example.quickcash3130;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.quickcash3130.Models.JobData;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class PostJobActivity extends AppCompatActivity {

    private EditText inputTitle, inputDescription, inputCategory, inputDuration;
    private Button btnPostJob, btnAddLocation;
    private TextView locationDisplayText;
    private FusedLocationProviderClient fusedLocationClient;
    private double jobLatitude = 0.0;
    private double jobLongitude = 0.0;
    private String jobLocationName = null;
    private ActivityResultLauncher<String[]> locationPermissionLauncher;
    private static final String TAG = "PostJobActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_job);

        inputTitle = findViewById(R.id.inputTitle);
        inputDescription = findViewById(R.id.inputDescription);
        inputCategory = findViewById(R.id.inputCategory);
        inputDuration = findViewById(R.id.inputDuration);
        btnPostJob = findViewById(R.id.btnPostJob);
        btnAddLocation = findViewById(R.id.btnAddLocation);
        locationDisplayText = findViewById(R.id.locationDisplayText);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize location permission launcher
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
                        Toast.makeText(this, "Location permission is required to add your location", Toast.LENGTH_LONG).show();
                    }
                }
        );

        btnPostJob.setOnClickListener(v -> postJobToFirebase());
        btnAddLocation.setOnClickListener(v -> requestLocationPermission());

        SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "");

        if (!role.equals("EMPLOYER")) {
            Toast.makeText(this, "Only employers can post jobs.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "No authenticated user found. Please login.", Toast.LENGTH_LONG).show();
            // Optionally, redirect to login activity
            // Intent intent = new Intent(PostJobActivity.this, LoginActivity.class);
            // startActivity(intent);
            finish();
        }
    }

    private void postJobToFirebase() {
        String title = inputTitle.getText().toString().trim();
        String description = inputDescription.getText().toString().trim();
        String category = inputCategory.getText().toString().trim();
        String duration = inputDuration.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || category.isEmpty() || duration.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Authentication error. User not signed in.", Toast.LENGTH_LONG).show();
            // Optionally, navigate to login
            finish(); // Or navigate to login
            return;
        }
        String employerId = currentUser.getUid();

        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("jobs");
        String jobId = jobsRef.push().getKey();

        if (jobId == null) {
            Toast.makeText(this, "Failed to generate job ID. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        JobData job;
        if (jobLatitude != 0.0 && jobLongitude != 0.0 && jobLocationName != null) {
            // Create job with location data
            job = new JobData(jobId, employerId, title, description, category, duration, jobLatitude, jobLongitude, jobLocationName);
        } else {
            // Create job without location data
            job = new JobData(jobId, employerId, title, description, category, duration);
        }

        jobsRef.child(jobId).setValue(job)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(PostJobActivity.this, "Job posted!", Toast.LENGTH_SHORT).show();
                    finish(); // Close activity after successful post
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to post job to Firebase: " + e.getMessage(), e);
                    Toast.makeText(PostJobActivity.this, "Failed to post job: " + e.getMessage(), Toast.LENGTH_LONG).show();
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

        btnAddLocation.setText("Getting location...");
        btnAddLocation.setEnabled(false);

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        jobLatitude = location.getLatitude();
                        jobLongitude = location.getLongitude();

                        // Convert coordinates to readable address
                        jobLocationName = getReadableLocation(jobLatitude, jobLongitude);

                        // Update UI
                        locationDisplayText.setText("📍 " + jobLocationName);
                        locationDisplayText.setVisibility(TextView.VISIBLE);
                        btnAddLocation.setText("Update location");
                        btnAddLocation.setEnabled(true);

                        Log.d(TAG, "Location set: " + jobLatitude + ", " + jobLongitude + " - " + jobLocationName);
                        Toast.makeText(this, "Location added successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        btnAddLocation.setText("Add my location");
                        btnAddLocation.setEnabled(true);
                        Toast.makeText(this, "Unable to get location. Please try again.", Toast.LENGTH_SHORT).show();
                        Log.w(TAG, "Location is null");
                    }
                })
                .addOnFailureListener(this, e -> {
                    btnAddLocation.setText("Add my location");
                    btnAddLocation.setEnabled(true);
                    Toast.makeText(this, "Failed to get location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
        return String.format("Location (%.4f, %.4f)", latitude, longitude);
    }
}