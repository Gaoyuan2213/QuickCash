package com.example.quickcash3130.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.R;
import com.example.quickcash3130.adapter.ApplicationAdapter;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * This activity displays all the jobs posted from an employer account.
 * This displays the applications from a specific job ID.
 */
public class EmployerJobDetailsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ApplicationAdapter adapter;
    private final List<JobApplicationData> applicationList = new ArrayList<>();
    private JobData job;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_job_details);

        TextView jobTitleText = findViewById(R.id.jobTitleText);
        recyclerView = findViewById(R.id.recyclerViewApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        job = getJobFromIntentExtra();

        jobTitleText.setText(Objects.requireNonNullElse(job.getTitle(), "Job Applications"));

        adapter = new ApplicationAdapter(applicationList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // reload applications every time page reloaded
        loadApplications();
    }

    private void loadApplications() {
        String jobId = job.getJobId();

        FirebaseManager.getInstance().getJobJobApplications(jobId, new JobApplicationsManager.GetCallback() {
            @Override
            public void resolve(List<JobApplicationData> applications) {
                applicationList.clear();
                applicationList.addAll(applications);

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
