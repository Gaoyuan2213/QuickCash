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
import android.widget.Toast;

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

    private EditText inputTitle, inputDescription, inputCategory, inputDuration, inputLocation;
    private Button btnPostJob;
    private FusedLocationProviderClient fusedLocationClient;
    private double jobLatitude = 0.0;
    private double jobLongitude = 0.0;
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

        btnPostJob.setOnClickListener(v -> postJobToFirebase());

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

        JobData job = new JobData(jobId, employerId, title, description, category, duration);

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
}