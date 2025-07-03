package com.example.quickcash3130;


import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log; // Import Log
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Button; // If you plan to use them
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.Models.JobData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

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
        String title = inputTitle.getText().toString().trim();
        String desc = inputDescription.getText().toString().trim();
        String category = inputCategory.getText().toString().trim();
        String duration = inputDuration.getText().toString().trim();

        if (title.isEmpty() || desc.isEmpty() || category.isEmpty() || duration.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("jobs");
        String jobId = jobsRef.push().getKey();

        JobData job = new JobData(jobId, uid, title, desc, category, duration);
        jobsRef.child(jobId).setValue(job).addOnSuccessListener(unused -> {
            Toast.makeText(this, "Job posted!", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
