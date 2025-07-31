package com.example.quickcash3130.view;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.R;
// Import FirebaseManager
import com.example.quickcash3130.controller.firebase.FirebaseManager;
// EditJobManager import is still needed for its Callbacks
import com.example.quickcash3130.controller.firebase.EditJobManager;
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.LocationData;
import com.google.android.gms.common.util.ArrayUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.gms.maps.model.LatLng;


import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class EditJobActivity extends AppCompatActivity {

    private static final String TAG = "EditJobActivity";

    private TextInputEditText titleEditText;
    private TextInputEditText descriptionEditText;
    private TextInputEditText durationEditText;
    private Spinner categoryEditSelect;
    private TextInputEditText locationNameEditText;
    private Button saveChangesButton;
    private ProgressBar progressBar;

    private String currentJobId;
    private String originalEmployerId; // To authorize the update
    private JobData currentJobData; // To hold the fetched job data

    // Add an instance of FirebaseManager
    private FirebaseManager firebaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_job);

        // Initialize FirebaseManager
        firebaseManager = FirebaseManager.getInstance();

        titleEditText = findViewById(R.id.editJobTitleEditText);
        descriptionEditText = findViewById(R.id.editJobDescriptionEditText);
        categoryEditSelect = findViewById(R.id.editCategorySelect);
        durationEditText = findViewById(R.id.editJobDurationEditText);
        locationNameEditText = findViewById(R.id.editJobLocationNameEditText);
        saveChangesButton = findViewById(R.id.saveJobChangesButton);
        progressBar = findViewById(R.id.editJobProgressBar);

        ArrayAdapter<CharSequence> categoriesAdapter =
                ArrayAdapter.createFromResource(this, R.array.categories, android.R.layout.simple_spinner_item);
        categoriesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoryEditSelect.setAdapter(categoriesAdapter);

        if (getIntent() != null && getIntent().hasExtra("JOB_ID_EXTRA")) {
            currentJobId = getIntent().getStringExtra("JOB_ID_EXTRA");
            if (currentJobId == null || currentJobId.isEmpty()) {
                Toast.makeText(this, "Error: Job ID is missing.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "Job ID is null or empty from intent extra.");
                finish();
                return;
            }
        } else {
            Toast.makeText(this, "Error: Job ID not provided.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Intent or JOB_ID_EXTRA is missing.");
            finish();
            return;
        }

        fetchJobDetails();

        saveChangesButton.setOnClickListener(v -> attemptSaveChanges());
    }

    private void fetchJobDetails() {
        showLoading(true);
        // Use FirebaseManager instance to call getJobDetails
        // The callback type is now EditJobManager.FetchJobDetailsCallback
        firebaseManager.getJobDetails(currentJobId, new EditJobManager.FetchJobDetailsCallback() {
            @Override
            public void onSuccess(JobData job) {
                currentJobData = job; // Store for comparison and access to original data
                originalEmployerId = job.getEmployerId(); // Crucial for update authorization
                populateJobDetails(job);
                showLoading(false);
            }

            @Override
            public void onFailure(Exception e) {
                showLoading(false);
                Log.e(TAG, "Failed to fetch job details for ID: " + currentJobId, e);
                Toast.makeText(EditJobActivity.this, "Failed to load job details: " + e.getMessage(), Toast.LENGTH_LONG).show();
                finish(); // Can't edit if we can't load
            }
        });
    }

    private void populateJobDetails(JobData job) {
        // find the index of the job's category from the dropdown
        String category = job.getCategory();
        String[] categories = getResources().getStringArray(R.array.categories);
        int categoryIndex = categories.length-1; // default is last category, which is misc.
        for (int i = 0; i < categories.length; i++) {
            if (category.equals(categories[i])) {
                categoryIndex = i;
            }
        }

        titleEditText.setText(job.getTitle());
        descriptionEditText.setText(job.getDescription());
        categoryEditSelect.setSelection(categoryIndex);
        durationEditText.setText(job.getDuration());
        if (job.getLocation() != null) {
            locationNameEditText.setText(job.getLocation().getName());
        } else {
            locationNameEditText.setText("");
        }
    }

    private void attemptSaveChanges() {
        String title = Objects.requireNonNull(titleEditText.getText()).toString().trim();
        String description = Objects.requireNonNull(descriptionEditText.getText()).toString().trim();
        String category = Objects.requireNonNull(categoryEditSelect.getSelectedItem()).toString().trim();
        String duration = Objects.requireNonNull(durationEditText.getText()).toString().trim();
        String locationName = Objects.requireNonNull(locationNameEditText.getText()).toString().trim();

        if (TextUtils.isEmpty(title)) {
            titleEditText.setError("Title is required.");
            titleEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(description)) {
            descriptionEditText.setError("Description is required.");
            descriptionEditText.requestFocus();
            return;
        }
        // Add more validation as needed for category, duration etc.

        showLoading(true);

        Map<String, Object> updatedJobDataMap = new HashMap<>();
        updatedJobDataMap.put("title", title);
        updatedJobDataMap.put("description", description);
        updatedJobDataMap.put("category", category);
        updatedJobDataMap.put("duration", duration);

        LocationData newLocationData = null;
        if (!TextUtils.isEmpty(locationName)) {
            boolean locationNameChanged = currentJobData == null || currentJobData.getLocation() == null ||
                    !locationName.equals(currentJobData.getLocation().getName());

            if (locationNameChanged) {
                LatLng newLatLng = LocationConverterManager.getLocationLatLngFromName(this, locationName);
                if (newLatLng != null) {
                    newLocationData = new LocationData(newLatLng.latitude, newLatLng.longitude, locationName);
                } else {
                    showLoading(false);
                    Toast.makeText(this, "Could not find coordinates for location: " + locationName + ". Please check the name or leave it blank.", Toast.LENGTH_LONG).show();
                    locationNameEditText.setError("Invalid location name");
                    locationNameEditText.requestFocus();
                    return;
                }
            } else if (currentJobData != null && currentJobData.getLocation() != null) {
                newLocationData = currentJobData.getLocation();
            }
        }
        updatedJobDataMap.put("location", newLocationData);


        if (originalEmployerId == null || originalEmployerId.isEmpty()) {
            Log.e(TAG, "Original Employer ID is missing. Cannot authorize update for job ID: " + currentJobId);
            Toast.makeText(this, "Error: Cannot authorize update. Missing original employer ID.", Toast.LENGTH_LONG).show();
            showLoading(false);
            return;
        }

        // Use FirebaseManager instance to call updateJob
        // The callback type is now EditJobManager.UpdateJobCallback
        firebaseManager.updateJob(currentJobId, updatedJobDataMap, originalEmployerId, new EditJobManager.UpdateJobCallback() {
            @Override
            public void onSuccess() {
                showLoading(false);
                Toast.makeText(EditJobActivity.this, "Job updated successfully!", Toast.LENGTH_SHORT).show();
                setResult(Activity.RESULT_OK); // Signal EmployerPostings to refresh
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                showLoading(false);
                Log.e(TAG, "Failed to update job ID: " + currentJobId, e);
                Toast.makeText(EditJobActivity.this, "Failed to update job: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            saveChangesButton.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            saveChangesButton.setEnabled(true);
        }
    }
}
