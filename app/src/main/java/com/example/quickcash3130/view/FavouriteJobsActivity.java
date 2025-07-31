package com.example.quickcash3130.view;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.R;
import com.example.quickcash3130.adapter.JobAdapter;
import com.example.quickcash3130.controller.firebase.FindJobsManager;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.UserFavouritesManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;

/**
 * This activity displays all the jobs an employer favourited.
 */
public class FavouriteJobsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private JobAdapter adapter;
    private final List<JobData> favouritedJobs = new ArrayList<>();
    private LatLng userLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourite_jobs);

        recyclerView = findViewById(R.id.recyclerViewJobs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new JobAdapter(favouritedJobs, this, userLatLng, Role.EMPLOYEE);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() != Role.EMPLOYEE) {
                    Toast.makeText(FavouriteJobsActivity.this, "Must be employee to see favourite jobs", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                getFavouritedJobs();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(FavouriteJobsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        LocationPermissionManager.getInstance(this).getLocation(getLocationListener);
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocationPermissionManager.getInstance(this).removeListener(getLocationListener);
    }

    private void getFavouritedJobs() {
        FirebaseManager.getInstance().getEmployeeFavouritedJobs(new UserFavouritesManager.GetCallback() {
            @Override
            public void resolve(List<String> favouriteJobIds) {
                FirebaseManager.getInstance().findJobs(new FindJobsManager.Callback() {
                    @Override
                    public void resolve(List<JobData> jobs) {
                        favouritedJobs.clear();
                        for (JobData job : jobs) {
                            if (favouriteJobIds.contains(job.getJobId())) {
                                favouritedJobs.add(job);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void reject(Exception e) {
                        Toast.makeText(FavouriteJobsActivity.this, "Failed to get jobs", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(FavouriteJobsActivity.this, "Failed to get favourites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * the listener for getting the location
     */
    private final LocationPermissionManager.Listener getLocationListener = locationData -> {
        this.userLatLng = new LatLng(locationData.getLatitude(), locationData.getLongitude());
        adapter.setUserLatLng(userLatLng);
        adapter.notifyDataSetChanged();
    };
}
