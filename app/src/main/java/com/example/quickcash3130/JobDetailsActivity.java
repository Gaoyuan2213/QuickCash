package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log; // Import Log
import android.widget.TextView;
import android.widget.Button; // If you plan to use them

import androidx.appcompat.app.AppCompatActivity;

public class JobDetailsActivity extends AppCompatActivity {

    private static final String TAG = "JobDetailsActivity"; // For logging

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_details);

        Log.d(TAG, "onCreate started"); // Log when activity starts

        TextView titleView = findViewById(R.id.jobTitleText);
        TextView descView = findViewById(R.id.jobDescriptionText);
        TextView categoryView = findViewById(R.id.jobCategoryText);
        TextView locationView = findViewById(R.id.jobLocationText);
        TextView durationView = findViewById(R.id.jobDurationText);
        // Assuming you might add listeners later:
        // Button viewOnMapButton = findViewById(R.id.viewOnMapBtn);
        // Button applyNowButton = findViewById(R.id.applyNowBtn);

        Intent intent = getIntent();

        if (intent == null) {
            Log.e(TAG, "Intent is null. Cannot display job details.");
            // Optionally, show a Toast to the user and finish
            // Toast.makeText(this, "Error: Could not load job details.", Toast.LENGTH_LONG).show();
            finish(); // Can't proceed without an intent
            return;
        }

        // Helper method to safely get string extras
        String jobTitle = safeGetStringExtra(intent, "job_title", "Title N/A");
        String jobDesc = safeGetStringExtra(intent, "job_desc", "Description N/A");
        String jobCategory = safeGetStringExtra(intent, "job_category", "Category N/A");
        String jobLocation = safeGetStringExtra(intent, "job_location", "Location N/A");
        String jobDuration = safeGetStringExtra(intent, "job_duration", "Duration N/A");

        Log.d(TAG, "Job Title from Intent: " + jobTitle); // Log retrieved values

        // Check if TextViews are found (though less likely to be null if IDs are correct)
        if (titleView != null) {
            titleView.setText(jobTitle);
        } else {
            Log.e(TAG, "jobTitleText TextView not found!");
        }

        if (descView != null) {
            descView.setText("Job Description:\n" + jobDesc);
        } else {
            Log.e(TAG, "jobDescriptionText TextView not found!");
        }

        if (categoryView != null) {
            categoryView.setText("Category: " + jobCategory);
        } else {
            Log.e(TAG, "jobCategoryText TextView not found!");
        }

        if (locationView != null) {
            locationView.setText("Location: " + jobLocation);
        } else {
            Log.e(TAG, "jobLocationText TextView not found!");
        }

        if (durationView != null) {
            durationView.setText("Duration: " + jobDuration);
        } else {
            Log.e(TAG, "jobDurationText TextView not found!");
        }

        Log.d(TAG, "onCreate finished setting up views");

        // TODO: Add OnClickListeners for viewOnMapBtn and applyNowBtn if needed
        // viewOnMapButton.setOnClickListener(v -> { /* ... */ });
        // applyNowButton.setOnClickListener(v -> { /* ... */ });
    }

    // Helper method to safely get string extras from an Intent
    private String safeGetStringExtra(Intent intent, String key, String defaultValue) {
        if (intent.hasExtra(key)) {
            String value = intent.getStringExtra(key);
            return value != null ? value : defaultValue;
        }
        Log.w(TAG, "Intent extra '" + key + "' not found. Using default value: " + defaultValue);
        return defaultValue;
    }
}