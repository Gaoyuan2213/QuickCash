package com.example.quickcash3130.view;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.R;
import com.example.quickcash3130.adapter.JobAdapter; // Make sure this is the modified adapter
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.firebase.EditJobManager;

import java.util.ArrayList;
import java.util.List;

/**
 * This activity shows and manages the postings of an employer.
 */
public class EmployerPostings extends AppCompatActivity {

    private RecyclerView recyclerView;
    private JobAdapter jobAdapter;
    private final List<JobData> jobList = new ArrayList<>();
    private static final int EDIT_JOB_REQUEST_CODE = 101;

    // The JobManagementActionsListener interface you defined earlier might be redundant
    // if JobAdapter.JobItemActionsListener serves the same purpose directly.
    // If you want EmployerPostings to implement JobAdapter.JobItemActionsListener directly,
    // you can do that instead of having a separate interface here.
    // For this example, I'll use an anonymous inner class for the listener.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_postings);

        recyclerView = findViewById(R.id.recyclerViewJobs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize JobAdapter using the constructor that accepts the JobItemActionsListener
        jobAdapter = new JobAdapter(jobList, this, null, Role.EMPLOYER, new JobAdapter.JobItemActionsListener() {
            @Override
            public void onEditJobClicked(JobData job) {
                if (job.getJobId() == null || job.getJobId().isEmpty()) {
                    Toast.makeText(EmployerPostings.this, "Cannot edit job: Job ID is missing.", Toast.LENGTH_SHORT).show();
                    Log.e("EmployerPostings", "Attempted to edit job with null or empty ID: " + job.getTitle());
                    return;
                }
                Log.d("EmployerPostings", "Edit job clicked: " + job.getTitle() + " (ID: " + job.getJobId() + ")");
                Intent editIntent = new Intent(EmployerPostings.this, EditJobActivity.class);
                editIntent.putExtra("JOB_ID_EXTRA", job.getJobId());
                // You might also want to pass job.getEmployerId() if EditJobActivity needs it for verification,
                // though EditJobManager should ideally handle authorization based on the current Firebase user.
                startActivityForResult(editIntent, EDIT_JOB_REQUEST_CODE);
            }

            // If you add onDeleteJobClicked to the interface in JobAdapter:
            /*
            @Override
            public void onDeleteJobClicked(JobData job) {
                // Implement delete confirmation and logic here
                // e.g., show AlertDialog, then call a method in EditJobManager to delete
                Log.d("EmployerPostings", "Delete job clicked: " + job.getTitle());
                // Example: new AlertDialog.Builder(EmployerPostings.this) ... show();
            }
            */
        });
        recyclerView.setAdapter(jobAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() != Role.EMPLOYER) {
                    Toast.makeText(EmployerPostings.this, "Must be an employer to see employer postings.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                fetchEmployerJobs();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(EmployerPostings.this, "Error fetching user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void fetchEmployerJobs() {
        // Optional: Show a loading indicator (e.g., ProgressBar)
        FirebaseManager.getInstance().getJobsForCurrentEmployer(new EditJobManager.FetchJobsCallback() {
            @Override
            public void onSuccess(List<JobData> jobs) {
                // Optional: Hide loading indicator
                jobList.clear();
                if (jobs != null && !jobs.isEmpty()) {
                    jobList.addAll(jobs);
                } else {
                    Toast.makeText(EmployerPostings.this, "No jobs posted yet.", Toast.LENGTH_SHORT).show();
                }
                jobAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception e) {
                // Optional: Hide loading indicator
                Toast.makeText(EmployerPostings.this, "Failed to fetch jobs: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("EmployerPostings", "Error fetching employer jobs", e);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == EDIT_JOB_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                Toast.makeText(this, "Job data potentially changed. Refreshing list...", Toast.LENGTH_SHORT).show();
                fetchEmployerJobs(); // Refresh the list
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Log.d("EmployerPostings", "EditJobActivity was canceled.");
                // No action needed, or specific logic if the user explicitly canceled.
            }
            // You could also handle other custom result codes from EditJobActivity if needed.
        }
    }
}
