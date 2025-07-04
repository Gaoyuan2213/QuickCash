package com.example.quickcash3130;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Adapter.JobAdapter;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.FindJobsManager;
import com.example.quickcash3130.controller.UserManager;

import java.util.ArrayList;
import java.util.List;


public class FindJobsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private JobAdapter adapter;
    private List<JobData> jobList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_jobs);

        recyclerView = findViewById(R.id.jobRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        jobList = new ArrayList<>();
        adapter = new JobAdapter(jobList, this);
        recyclerView.setAdapter(adapter);

        loadJobs();
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                if (user.getRole() == Role.EMPLOYER) {
                    Toast.makeText(FindJobsActivity.this, "Employers cannot search for jobs", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(FindJobsActivity.this, DashboardActivity.class);
                    startActivity(intent);
                }
            }

            @Override
            public void reject(Exception e) {
                if (FirebaseManager.getInstance().isLoggedIn()) {
                    Toast.makeText(FindJobsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(FindJobsActivity.this, DashboardActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(FindJobsActivity.this, "Not logged in", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(FindJobsActivity.this, MainActivity.class);
                    startActivity(intent);
                }
            }
        });
    }

    private void loadJobs() {
        FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
            @Override
            public void resolve(List<JobData> jobs) {
                jobList.clear();
                jobList.addAll(jobs);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(FindJobsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
