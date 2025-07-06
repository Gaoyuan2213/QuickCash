package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.Core.JobApplication;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class JobDetailsActivity extends AppCompatActivity {

    private static final String TAG = "JobDetailsActivity";

    private TextView titleView, descView, categoryView, locationView, durationView;
    private Button applyNowBtn; // Changed from local to member
     private Button viewOnMapBtn; // Keep if you use it

    private String currentJobId; // Essential for application logic
    private String currentUserUid;
    private DatabaseReference jobSpecificRef; // Reference to /jobs/{currentJobId}
    // No need for a separate jobApplicationsRef if using multi-path updates to root

    private boolean hasApplied = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_details);

        Log.d(TAG, "onCreate started");

        titleView = findViewById(R.id.jobTitleText);
        descView = findViewById(R.id.jobDescriptionText);
        categoryView = findViewById(R.id.jobCategoryText);
        locationView = findViewById(R.id.jobLocationText);
        durationView = findViewById(R.id.jobDurationText);
        applyNowBtn = findViewById(R.id.applyNowBtn); // Initialize the button
         viewOnMapBtn = findViewById(R.id.viewOnMapBtn);


        Intent intent = getIntent();
        if (intent == null) {
            Log.e(TAG, "Intent is null. Cannot display job details.");
            Toast.makeText(this, "Error: Could not load job details.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- Crucial: Get the Job ID ---
        // Assuming you pass "job_id" from the previous activity.
        // If you are passing the whole JobData object, extract the ID from it.
        currentJobId = intent.getStringExtra("job_id"); // Or your key for the job ID

        if (currentJobId == null || currentJobId.isEmpty()) {
            Log.e(TAG, "Job ID is missing in Intent. Cannot proceed with application logic.");
            Toast.makeText(this, "Error: Job ID missing.", Toast.LENGTH_LONG).show();
            // Display static data if available, but application logic will be disabled
            // Or finish();
        }

        // --- User Authentication Check ---
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            currentUserUid = user.getUid();
        } else {
            Log.e(TAG, "User not authenticated. Application functionality disabled.");
            Toast.makeText(this, "You must be logged in to apply.", Toast.LENGTH_LONG).show();
            applyNowBtn.setEnabled(false); // Disable apply if not logged in
            // Potentially finish() or redirect to login
        }

        // --- Set up Firebase references if we have IDs ---
        if (currentJobId != null && !currentJobId.isEmpty()) {
            jobSpecificRef = FirebaseDatabase.getInstance().getReference("jobs").child(currentJobId);
        }


        // --- Display Job Details (from your existing logic) ---
        String jobTitle = safeGetStringExtra(intent, "job_title", "Title N/A");
        String jobDesc = safeGetStringExtra(intent, "job_desc", "Description N/A");
        String jobCategory = safeGetStringExtra(intent, "job_category", "Category N/A");
        double jobLatitude = intent.getDoubleExtra("job_latitude", Double.NaN);
        double jobLongitude = intent.getDoubleExtra("job_longitude", Double.NaN);
        String jobLocation = safeGetStringExtra(intent, "job_location", "Location N/A");
        String jobDuration = safeGetStringExtra(intent, "job_duration", "Duration N/A");

        Log.d(TAG, "Job Title from Intent: " + jobTitle);

        if (titleView != null) titleView.setText(jobTitle);
        if (descView != null) descView.setText("Job Description:\n" + jobDesc);
        if (categoryView != null) categoryView.setText("Category: " + jobCategory);
        if (locationView != null) locationView.setText("Location: " + jobLocation);
        if (durationView != null) durationView.setText("Duration: " + jobDuration);

        // --- Application Logic ---
        if (currentUserUid != null && jobSpecificRef != null) {
            checkIfUserHasApplied(); // Check and update button state
        } else {
            applyNowBtn.setEnabled(false); // Disable if no user or job ID
            if (currentUserUid == null) Log.w(TAG, "currentUserUid is null, cannot check application status.");
            if (jobSpecificRef == null) Log.w(TAG, "jobSpecificRef is null, cannot check application status.");
        }

        applyNowBtn.setOnClickListener(v -> {
            if (currentUserUid == null) {
                Toast.makeText(JobDetailsActivity.this, "Please login to apply.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentJobId == null || currentJobId.isEmpty()){
                Toast.makeText(JobDetailsActivity.this, "Cannot apply: Job ID is missing.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (hasApplied) {
                Toast.makeText(JobDetailsActivity.this, "You have already applied for this job.", Toast.LENGTH_SHORT).show();
            } else {
                showApplicationDialog();
            }
        });

        // if the location is not given, disable the view on map button
        if (Double.isNaN(jobLatitude) || Double.isNaN(jobLongitude)) {
            viewOnMapBtn.setEnabled(false);

        // if the location is given, go to the maps page on click
        } else {
            viewOnMapBtn.setEnabled(true);
            viewOnMapBtn.setOnClickListener(v -> {
                Intent mapIntent = new Intent(JobDetailsActivity.this, ViewOnMapsActivity.class);
                mapIntent.putExtra("latitude", jobLatitude);
                mapIntent.putExtra("longitude", jobLongitude);
                mapIntent.putExtra("locationName", jobLocation);
                startActivity(mapIntent);
            });
        }

        Log.d(TAG, "onCreate finished setting up views and listeners");
    }

    private void checkIfUserHasApplied() {
        if (jobSpecificRef == null || currentUserUid == null) {
            Log.w(TAG, "Cannot check application status: jobSpecificRef or currentUserUid is null.");
            applyNowBtn.setText("Apply Now"); // Default state
            applyNowBtn.setEnabled(true);    // Default state
            return;
        }

        jobSpecificRef.child("applied_users").child(currentUserUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && Boolean.TRUE.equals(snapshot.getValue(Boolean.class))) {
                            hasApplied = true;
                            applyNowBtn.setText("Applied");
                            applyNowBtn.setEnabled(false);
                            Log.d(TAG, "User " + currentUserUid + " has already applied for job " + currentJobId);
                        } else {
                            hasApplied = false;
                            applyNowBtn.setText("Apply Now");
                            applyNowBtn.setEnabled(true);
                            Log.d(TAG, "User " + currentUserUid + " has not yet applied for job " + currentJobId);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to check application status: " + error.getMessage());
                        Toast.makeText(JobDetailsActivity.this, "Error checking application status.", Toast.LENGTH_SHORT).show();
                        // Keep button enabled as a fallback, or handle more gracefully
                        applyNowBtn.setText("Apply Now");
                        applyNowBtn.setEnabled(true);
                    }
                });
    }

    private void showApplicationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Apply for: " + titleView.getText());

        final EditText messageInput = new EditText(this);
        messageInput.setHint("Enter your message (optional)");
        messageInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        messageInput.setLines(3);
        messageInput.setPadding(30, 30, 30, 30);
        builder.setView(messageInput);

        builder.setPositiveButton("Submit Application", (dialog, which) -> {
            String message = messageInput.getText().toString().trim();

            if (currentJobId == null || currentUserUid == null) {
                Toast.makeText(this, "Error: Missing job or user information.", Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
            String applicationPushKey = rootRef.child("job_applications").child(currentJobId).push().getKey();

            if (applicationPushKey == null) {
                Toast.makeText(JobDetailsActivity.this, "Failed to generate application ID.", Toast.LENGTH_SHORT).show();
                return;
            }


            com.example.quickcash3130.Core.UserAttributes.ID employeeIdObject;
            try {

                employeeIdObject = new com.example.quickcash3130.Core.UserAttributes.ID(currentUserUid);
            } catch (Exception e) {
                Log.e(TAG, "Failed to create employee ID object: " + e.getMessage());
                Toast.makeText(JobDetailsActivity.this, "Error processing user ID.", Toast.LENGTH_SHORT).show();
                return;
            }

            com.example.quickcash3130.Core.RustTypes.Result<JobApplication> appResult =
                    JobApplication.newJobApplication(
                            applicationPushKey,
                            currentJobId,
                            employeeIdObject,
                            message
                    );

            if (appResult.isError()) {
                String errorMessage = (appResult.getError() != null && appResult.getError().getMessage() != null)
                        ? appResult.getError().getMessage()
                        : "Failed to create application object.";
                Toast.makeText(JobDetailsActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                Log.e(TAG, "JobApplication creation error: " + errorMessage);
                return;
            }

            JobApplication applicationToSave = appResult.unwrap();
            // --- END OF CORRECTED SECTION ---

            Map<String, Object> childUpdates = new HashMap<>();
            childUpdates.put("/job_applications/" + currentJobId + "/" + applicationPushKey, applicationToSave);
            childUpdates.put("/jobs/" + currentJobId + "/applied_users/" + currentUserUid, true);

            rootRef.updateChildren(childUpdates)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Application submitted successfully for job " + currentJobId + " by user " + currentUserUid);
                        Toast.makeText(JobDetailsActivity.this, "Application submitted!", Toast.LENGTH_SHORT).show();
                        hasApplied = true;
                        applyNowBtn.setText("Applied");
                        applyNowBtn.setEnabled(false);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to submit application: " + e.getMessage());
                        Toast.makeText(JobDetailsActivity.this, "Failed to submit application: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private String safeGetStringExtra(Intent intent, String key, String defaultValue) {
        if (intent.hasExtra(key)) {
            String value = intent.getStringExtra(key);
            // Check if value is not null before returning, otherwise return default.
            // This also handles cases where an explicit null might have been put as an extra.
            return value != null ? value : defaultValue;
        }
        Log.w(TAG, "Intent extra '" + key + "' not found. Using default value: " + defaultValue);
        return defaultValue;
    }
}