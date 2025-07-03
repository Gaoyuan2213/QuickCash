package com.example.quickcash3130;


import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button; // If you plan to use them
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.Core.Jobs;
import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.ID;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.type.LatLng;
import com.google.type.LatLngOrBuilder;

import kotlinx.coroutines.Job;

public class PostJobActivity extends AppCompatActivity {

    private EditText inputTitle, inputDescription, inputCategory, inputDuration;
    private Button btnPostJob;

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
            finish(); // Prevents access to this screen
        }
    }

    private void postJobToFirebase() {
        String title = inputTitle.getText().toString();
        String desc = inputDescription.getText().toString();
        String category = inputCategory.getText().toString();
        String duration = inputDuration.getText().toString();

        // String jobId,
        // ID employerId,
        // String title,
        // String description,
        // // @NonNull LatLng location,
        // String category,
        // String duration

        ID employer_id = new ID(FirebaseAuth.getInstance().getCurrentUser().getUid());
        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("jobs");
        String jobId = jobsRef.push().getKey();

        Result<Jobs> maybe_job = Jobs.newJob(
                jobId,
                employer_id,
                title,
                desc,
                category,
                duration
        );

        if (maybe_job.isError()) {
            String error = maybe_job.getError().getMessage();
            // Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            return;
        }

        Jobs job = maybe_job.unwrap(); // this is okay because the error was checked.

        // Jobs job = new Jobs(jobId, uid, title, desc, category, duration);
        jobsRef.child(jobId).setValue(job).addOnSuccessListener(unused -> {
            Toast.makeText(this, "Job posted!", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}