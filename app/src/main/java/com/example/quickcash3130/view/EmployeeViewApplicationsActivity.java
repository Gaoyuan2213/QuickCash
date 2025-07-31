package com.example.quickcash3130.view;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.R;
import com.example.quickcash3130.adapter.JobWithApplicationAdapter;
import com.example.quickcash3130.controller.firebase.FindJobsManager;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.JobWithAppData;
import com.example.quickcash3130.model.userattribute.Role;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;

public class EmployeeViewApplicationsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private JobWithApplicationAdapter adapter;
    private final List<JobWithAppData> appliedJobs = new ArrayList<>();
    private LatLng userLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_applications);

        recyclerView = findViewById(R.id.recyclerViewJobs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new JobWithApplicationAdapter(appliedJobs, this);
        adapter.setUserLatLng(userLatLng);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() != Role.EMPLOYEE) {
                    Toast.makeText(EmployeeViewApplicationsActivity.this, "Must be employee to see applied jobs", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                fetchEmployeeJobs(user.getId());
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(EmployeeViewApplicationsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // detect the user's location
        LocationPermissionManager.getInstance(this).getLocation(getLocationListener);
    }

    @Override
    protected void onPause() {
        super.onPause();

        // remove the listener for detecting the user's location, clean up
        LocationPermissionManager.getInstance(this).removeListener(getLocationListener);
    }

    private void fetchEmployeeJobs(String employeeId) {
        FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
            @Override
            public void resolve(List<JobData> jobs) {
                FirebaseManager.getInstance().getEmployeeJobApplications(new JobApplicationsManager.GetCallback() {
                    @Override
                    public void resolve(List<JobApplicationData> applications) {
                        appliedJobs.clear();
                        for (JobApplicationData app : applications) {
                            for (JobData job : jobs) {
                                if (app.getJobId().equals(job.getJobId())) {
                                    appliedJobs.add(new JobWithAppData(job, app));
                                    break;
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void reject(Exception e) {
                        Toast.makeText(EmployeeViewApplicationsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(EmployeeViewApplicationsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * the listener for getting the location
     */
    private final LocationPermissionManager.Listener getLocationListener = locationData -> {
        this.userLatLng = new LatLng(locationData.getLatitude(), locationData.getLongitude());
        // update the recycler view to reflect this new location and sorting
        adapter.setUserLatLng(userLatLng);
        adapter.notifyDataSetChanged();
    };
}
