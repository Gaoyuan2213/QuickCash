package com.example.quickcash3130.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.R;
import com.example.quickcash3130.controller.firebase.UserFavouritesManager;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.controller.firebase.ApplyForJobManager;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;
import com.example.quickcash3130.controller.firebase.UserManager;

import java.io.Serializable;
import java.util.List;

public class JobDetailsActivity extends AppCompatActivity {

    private static final String TAG = "JobDetailsActivity";
    private TextView titleView;
    private TextView descView;
    private TextView categoryView;
    private TextView locationView;
    private TextView durationView;
    private Button applyNowBtn; // Changed from local to member
     private Button viewOnMapBtn; // Keep if you use it
    private JobData job;
    private boolean hasApplied = false;
    private Button favouriteBtn;
    private boolean isFavourited = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_details);

        getViewElements();

        job = getJobFromIntentExtra();
        if (job == null) {
            Log.e(TAG, "Could not get job details.");
            Toast.makeText(this, "Error: Could not load job details.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadJobInfo();
        initViewOnMapBtn();
        initApplyBtn();
        initFavouriteBtn();
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() == Role.EMPLOYER) {
                    Toast.makeText(JobDetailsActivity.this, "Employers cannot view this page", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(JobDetailsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        FirebaseManager.getInstance().getEmployeeJobApplications(new JobApplicationsManager.GetCallback() {
            @Override
            public void resolve(List<JobApplicationData> applications) {
                // if any applications are for this job, the user has already applied, so do not let them apply again
                if (applications.stream().anyMatch(application -> application.getJobId().equals(job.getJobId()))) {
                    hasApplied = true;
                    updateApplyBtn();

                    // if not yet applied for job, enable apply button
                } else {
                    hasApplied = false;
                    updateApplyBtn();
                }
            }

            @Override
            public void reject(Exception e) {
                // if something went wrong, do not let user apply for job and inform them of error
                Toast.makeText(JobDetailsActivity.this, "Cannot apply: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                hasApplied = true;
                updateApplyBtn();
            }
        });

        FirebaseManager.getInstance().getEmployeeFavouritedJobs(new UserFavouritesManager.GetCallback() {
            @Override
            public void resolve(List<String> favourites) {
                isFavourited = favourites.contains(job.getJobId());
                updateFavouriteBtn();
            }

            @Override
            public void reject(Exception e) {
                isFavourited = false;
                updateFavouriteBtn();
            }
        });
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        titleView = findViewById(R.id.jobTitleText);
        descView = findViewById(R.id.jobDescriptionText);
        categoryView = findViewById(R.id.jobCategoryText);
        locationView = findViewById(R.id.jobLocationText);
        durationView = findViewById(R.id.jobDurationText);
        applyNowBtn = findViewById(R.id.applyNowBtn);
        viewOnMapBtn = findViewById(R.id.viewOnMapBtn);
        favouriteBtn = findViewById(R.id.favouriteBtn);
    }

    /**
     * method loads the job info from the job data, and displays it on the screen
     */
    private void loadJobInfo() {
        titleView.setText(job.getTitle());
        descView.setText("Job Description:\n" + job.getDescription());
        categoryView.setText("Category: " + job.getCategory());
        locationView.setText("Location: " + job.getLocationName());
        durationView.setText("Duration: " + job.getDuration());
    }

    /**
     * method initializes the view on map button to show the location on a map on click
     */
    private void initViewOnMapBtn() {
        // if the location is not given, disable the view on map button
        LocationData jobLocation = job.getLocation();
        if (jobLocation == null) {
            viewOnMapBtn.setEnabled(false);

        // if the location is given, go to the maps page on click
        } else {
            viewOnMapBtn.setEnabled(true);
            viewOnMapBtn.setOnClickListener(v -> {
                Intent mapIntent = new Intent(JobDetailsActivity.this, ViewOnMapsActivity.class);
                mapIntent.putExtra("latitude", jobLocation.getLatitude());
                mapIntent.putExtra("longitude", jobLocation.getLongitude());
                mapIntent.putExtra("locationName", jobLocation.getName());
                startActivity(mapIntent);
            });
        }
    }

    /**
     * method initializes the apply now button to commence the application process on click
     */
    private void initApplyBtn() {
        applyNowBtn.setOnClickListener(v -> {
            if (hasApplied) {
                Toast.makeText(JobDetailsActivity.this, "Already applied to job", Toast.LENGTH_SHORT).show();
                return;
            }
            showApplicationDialog();
        });
    }


    /**
     * method updates the status of the apply button, being either clickable or informing
     *    that the user already applied, based on the applications stored in Firebase
     */
    private void updateApplyBtn() {
        if (hasApplied) {
            applyNowBtn.setText("Applied");
            applyNowBtn.setEnabled(false);
        } else {
            applyNowBtn.setText("Apply Now");
            applyNowBtn.setEnabled(true);
        }
    }

    /**
     * method initializes the favourite button to commence the application process on click
     */
    private void initFavouriteBtn() {
        favouriteBtn.setEnabled(false);

        FirebaseManager.getInstance().getEmployeeFavouritedJobs(new UserFavouritesManager.GetCallback() {
            @Override
            public void resolve(List<String> favourites) {
                isFavourited = favourites.contains(job.getJobId());
                updateFavouriteBtn();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(JobDetailsActivity.this, "Could not load favourites", Toast.LENGTH_SHORT).show();
                isFavourited = false;
                updateFavouriteBtn();
            }
        });
    }

    /**
     * method updates the text on the favourite button, being either "Unfavourite" or "Favourite"
     */
    private void updateFavouriteBtn() {
        favouriteBtn.setText(isFavourited ? "Unfavourite" : "Favourite");
        favouriteBtn.setEnabled(true);

        favouriteBtn.setOnClickListener(v -> {
            if (isFavourited) {
                FirebaseManager.getInstance().removeFavourite(job.getJobId(), new UserFavouritesManager.SetCallback() {
                    @Override
                    public void resolve() {
                        isFavourited = false;
                        updateFavouriteBtn();
                    }

                    @Override
                    public void reject(Exception e) {
                        Toast.makeText(JobDetailsActivity.this, "Failed to unfavourite job", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                FirebaseManager.getInstance().addFavourite(job.getJobId(), new UserFavouritesManager.SetCallback() {
                    @Override
                    public void resolve() {
                        isFavourited = true;
                        updateFavouriteBtn();
                    }

                    @Override
                    public void reject(Exception e) {
                        Toast.makeText(JobDetailsActivity.this, "Failed to favourite job", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    /**
     * method shows the application dialog which prompts the user to enter a message and send the application
     * assumes that the user ID, job ID, and application permissions are all valid
     */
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

            FirebaseManager.getInstance().applyForJob(job.getJobId(), message, new ApplyForJobManager.Callback() {
                @Override
                public void resolve() {
                    Log.d(TAG, "Application submitted successfully for job '" + job.getTitle() + "'");
                    Toast.makeText(JobDetailsActivity.this, "Application submitted!", Toast.LENGTH_SHORT).show();
                    hasApplied = true;
                    updateApplyBtn();
                }

                @Override
                public void reject(Exception e) {
                    Log.e(TAG, "Failed to submit application: " + e.getMessage());
                    Toast.makeText(JobDetailsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * method tries to get the job from the intent extra, returning null if fail
     * @return the job data if successfully get from intent extra, otherwise return null
     */
    private JobData getJobFromIntentExtra() {
        Intent intent = getIntent();
        if (intent == null) { return null; }
        if (!intent.hasExtra("job")) { return null; }
        Serializable jobSerializable = intent.getSerializableExtra("job");
        if (!(jobSerializable instanceof JobData)) { return null; }
        return (JobData) jobSerializable;
    }
}