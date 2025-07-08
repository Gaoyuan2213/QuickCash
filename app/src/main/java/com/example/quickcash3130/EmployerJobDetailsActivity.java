package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Adapter.ApplicationAdapter;
import com.example.quickcash3130.Core.JobApplication;
import com.example.quickcash3130.Models.JobData;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class EmployerJobDetailsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ApplicationAdapter adapter;
    private List<JobApplication> applicationList = new ArrayList<>();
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

        loadApplications();
    }

    private void loadApplications() {
        String jobId = job.getJobId();
        if (jobId == null) {
            Toast.makeText(this, "Missing job ID", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("job_applications").child(jobId);

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applicationList.clear();
                for (DataSnapshot appSnap : snapshot.getChildren()) {
                    JobApplication app = appSnap.getValue(JobApplication.class);
                    if (app != null) {
                        applicationList.add(app);
                    }
                }
                adapter.notifyDataSetChanged();

                if (applicationList.isEmpty()) {
                    Toast.makeText(EmployerJobDetailsActivity.this, "No applications yet.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EmployerJobDetailsActivity.this, "Failed to load applications.", Toast.LENGTH_SHORT).show();
                Log.e("EmployerJobDetails", "Database error: " + error.getMessage());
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
