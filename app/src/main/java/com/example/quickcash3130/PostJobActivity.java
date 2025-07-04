package com.example.quickcash3130;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.UserManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PostJobActivity extends AppCompatActivity {

    private EditText inputTitle;
    private EditText inputDescription;
    private EditText inputCategory;
    private EditText inputDuration;
    private Button btnPostJob;
    private static final String TAG = "PostJobActivity";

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

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                if (user.getRole() != Role.EMPLOYER) {
                    Toast.makeText(PostJobActivity.this, "Only employers can post jobs.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(PostJobActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void postJobToFirebase() {
        String title = inputTitle.getText().toString().trim();
        String description = inputDescription.getText().toString().trim();
        String category = inputCategory.getText().toString().trim();
        String duration = inputDuration.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || category.isEmpty() || duration.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Authentication error. User not signed in.", Toast.LENGTH_LONG).show();
            // Optionally, navigate to login
            finish(); // Or navigate to login
            return;
        }
        String employerId = currentUser.getUid();

        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("jobs");
        String jobId = jobsRef.push().getKey();

        if (jobId == null) {
            Toast.makeText(this, "Failed to generate job ID. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        JobData job = new JobData(jobId, employerId, title, description, category, duration);

        jobsRef.child(jobId).setValue(job)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(PostJobActivity.this, "Job posted!", Toast.LENGTH_SHORT).show();
                    finish(); // Close activity after successful post
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to post job to Firebase: " + e.getMessage(), e);
                    Toast.makeText(PostJobActivity.this, "Failed to post job: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}