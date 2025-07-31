package com.example.quickcash3130.view;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.R;
import com.example.quickcash3130.adapter.ApplicationAdapter;
import com.example.quickcash3130.controller.firebase.EditJobManager;
import com.example.quickcash3130.model.ApplicationStatus;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;
import com.example.quickcash3130.model.LocationData;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * This activity displays all the jobs posted from an employer account.
 * This displays the applications from a specific job ID.
 */
public class EmployerJobDetailsActivity extends AppCompatActivity {

    private TextView jobTitleText;
    private TextView jobCategoryText;
    private TextView jobLocationText;
    private TextView jobDurationText;
    private TextView jobDescriptionText;
    private Button viewOnMapBtn;
    private Button editJobBtn;
    private Spinner filterSelectionSpinner;
    /**
     * This is the value  that is currently filtering the job applications.
     */
    private ApplicationStatus filter = ApplicationStatus.PENDING;
    private RecyclerView recyclerView;
    private ApplicationAdapter adapter;
    private final List<JobApplicationData> applicationList = new ArrayList<>();
    private JobData job;

    private static final String TAG = "EmployerJobDetails";
    private static final int EDIT_JOB_REQUEST_CODE = 102;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_job_details);

        job = getJobFromIntentExtra();
        if (job == null) {
            Toast.makeText(EmployerJobDetailsActivity.this, "Could not get job details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        getViewElements();
        loadJobInfo();
        initViewOnMapBtn();
        initEditJobBtn();
        setupJobFilterSpinner();

    }

    @Override
    protected void onResume() {
        super.onResume();

        // reload job info and applications every time page reloaded
        loadApplications();
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        jobTitleText = findViewById(R.id.jobTitleText);
        jobCategoryText = findViewById(R.id.jobCategoryText);
        jobLocationText = findViewById(R.id.jobLocationText);
        jobDurationText = findViewById(R.id.jobDurationText);
        jobDescriptionText = findViewById(R.id.jobDescriptionText);
        viewOnMapBtn = findViewById(R.id.viewOnMapBtn);
        editJobBtn = findViewById(R.id.editJobBtn);

        recyclerView = findViewById(R.id.recyclerViewApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ApplicationAdapter(applicationList, this);
        recyclerView.setAdapter(adapter);
    }

    /**
     * method loads the job info from the job data, and displays it on the screen
     */
    private void loadJobInfo() {
        jobTitleText.setText(job.getTitle());
        jobCategoryText.setText("Category: " + job.getCategory());
        jobLocationText.setText("Location:" + Objects.requireNonNullElse(job.getLocationName(), "not given"));
        jobDurationText.setText("Duration: " + job.getDuration());
        jobDescriptionText.setText("Job Description:\n" + job.getDescription());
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
                Intent mapIntent = new Intent(EmployerJobDetailsActivity.this, ViewOnMapsActivity.class);
                mapIntent.putExtra("latitude", jobLocation.getLatitude());
                mapIntent.putExtra("longitude", jobLocation.getLongitude());
                mapIntent.putExtra("locationName", jobLocation.getName());
                startActivity(mapIntent);
            });
        }
    }

    /**
     * method initializes the edit job button, enabling editing job details if this job is posted
     *    by this user
     */
    private void initEditJobBtn() {
        if (FirebaseManager.getInstance().getUserId().equals(job.getEmployerId())) {
            editJobBtn.setVisibility(View.VISIBLE);
            editJobBtn.setOnClickListener(v -> {
                Intent editIntent = new Intent(EmployerJobDetailsActivity.this, EditJobActivity.class);
                editIntent.putExtra("JOB_ID_EXTRA", job.getJobId());
                startActivityForResult(editIntent, EDIT_JOB_REQUEST_CODE);
            });

        } else {
            editJobBtn.setVisibility(View.GONE);
        }
    }

    private void loadApplications() {
        String jobId = job.getJobId();

        FirebaseManager.getInstance().getJobJobApplications(jobId, new JobApplicationsManager.GetCallback() {
            @Override
            public void resolve(List<JobApplicationData> applications) {

                // Filters the job applications
                ArrayList<JobApplicationData> filteredApplications = new ArrayList<>();
                for (JobApplicationData data : applications) {
                    if (data.getStatus().equals(filter.toString())) {
                        filteredApplications.add(data);
                    }
                }

                applicationList.clear();
                // applicationList.addAll(applications);
                applicationList.addAll(filteredApplications);

                adapter.notifyDataSetChanged();

                if (applicationList.isEmpty()) {
                    Toast.makeText(EmployerJobDetailsActivity.this, "No applications yet.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(EmployerJobDetailsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Loads the applications with the specified filter.
     * Under the hood, this sets the internal filter value and calls the regular
     * `loadApplications()` method.
     * @see EmployerJobDetailsActivity#loadApplications()
     */
    private void loadApplicationsWithFilter(ApplicationStatus filter) {
        this.filter = filter;
        loadApplications();
    }

    private void setupJobFilterSpinner() {

        filterSelectionSpinner = findViewById(R.id.filter_selection_spinner);

        // These are the values that can be selected in the dropdown.
        final ApplicationStatus[] filterOptions = {
                ApplicationStatus.PENDING,
                ApplicationStatus.ACCEPTED,
                ApplicationStatus.COMPLETE,
                ApplicationStatus.PAID,
                ApplicationStatus.DECLINED,
        };

        ArrayAdapter<ApplicationStatus> adapter = new ArrayAdapter<>(
                getApplicationContext(),
                android.R.layout.simple_spinner_item,
                filterOptions
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSelectionSpinner.setAdapter(adapter);

        filterSelectionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                ApplicationStatus statusFilter = filterOptions[position];
                loadApplicationsWithFilter(statusFilter);

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                loadApplications();
            }

        });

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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == EDIT_JOB_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                Toast.makeText(this, "Job data potentially changed. Refreshing list...", Toast.LENGTH_SHORT).show();
                FirebaseManager.getInstance().getJobDetails(job.getJobId(), new EditJobManager.FetchJobDetailsCallback() {
                    @Override
                    public void onSuccess(JobData job) {
                        EmployerJobDetailsActivity.this.job = job;
                        loadJobInfo();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Log.d(TAG, "Failed to get updated job details");
                        Toast.makeText(EmployerJobDetailsActivity.this, "Failed to get updated job details", Toast.LENGTH_SHORT).show();
                    }
                });
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Log.d(TAG, "EditJobActivity was canceled.");
                // No action needed, or specific logic if the user explicitly canceled.
            }
            // You could also handle other custom result codes from EditJobActivity if needed.
        }
    }
}