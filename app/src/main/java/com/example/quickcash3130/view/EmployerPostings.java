package com.example.quickcash3130.view;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.R;
import com.example.quickcash3130.adapter.JobAdapter;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.controller.firebase.FindJobsManager;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.UserManager;

import java.util.ArrayList;
import java.util.List;

/**
 * This activity shows the postings of employer.
 */
public class EmployerPostings extends AppCompatActivity {

    private RecyclerView recyclerView;
    private JobAdapter jobAdapter;
    private final List<JobData> jobList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_postings);

        recyclerView = findViewById(R.id.recyclerViewJobs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        jobAdapter = new JobAdapter(jobList, this, Role.EMPLOYER);
        recyclerView.setAdapter(jobAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() != Role.EMPLOYER) {
                    Toast.makeText(EmployerPostings.this, "Must be employer to see employer postings", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                fetchEmployerJobs(user.getId());
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(EmployerPostings.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    /**
     * method fetches the jobs that the given employer has posted
     * @param employerId the ID of the employer currently signed in
     */
    private void fetchEmployerJobs(String employerId) {
        FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
            @Override
            public void resolve(List<JobData> jobs) {
                jobList.clear();
                for (JobData job : jobs) {
                    if (job.getEmployerId().equals(employerId)) {
                        jobList.add(job);
                    }
                }
                jobAdapter.notifyDataSetChanged();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(EmployerPostings.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
