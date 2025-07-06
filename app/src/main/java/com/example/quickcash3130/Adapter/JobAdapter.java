package com.example.quickcash3130.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log; // Import Log
import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast; // Import Toast for error handling

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.EmployerJobDetailsActivity;
import com.example.quickcash3130.JobDetailsActivity;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.R;

import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    private final List<JobData> jobList;
    private final Context context;
    private static final String ADAPTER_TAG = "JobAdapter"; // For logging
    private final double userLatitude;
    private final double userLongitude;
    private final Role userRole;

    public JobAdapter(List<JobData> jobList, Context context, Role userRole) {
        this.jobList = jobList;
        this.context = context;
        this.userLatitude = 0.0;
        this.userLongitude = 0.0;
        this.userRole = userRole;
    }

    public JobAdapter(List<JobData> jobList, Context context, double userLatitude, double userLongitude, Role userRole) {
        this.jobList = jobList;
        this.context = context;
        this.userLatitude = userLatitude;
        this.userLongitude = userLongitude;
        this.userRole = userRole;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.job_item, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        // It's safer to use holder.getAdapterPosition() if you're modifying the list
        // but for a simple click, 'position' is usually fine if list modifications are handled correctly.
        final JobData job = jobList.get(position); // Use final for use in lambda

        if (job == null) {
            Log.e(ADAPTER_TAG, "Job object is null at position: " + position);
            return;
        }

        holder.title.setText(job.title);
        holder.category.setText("Category: " + job.category);
        holder.duration.setText("Duration: " + job.duration);

        // Show distance if user location is available and job has location
        if (userLatitude != 0.0 && userLongitude != 0.0 && job.latitude != 0.0 && job.longitude != 0.0) {
            float distance = calculateDistance(userLatitude, userLongitude, job.latitude, job.longitude);
            holder.distance.setText(String.format("Distance: %.1f km", distance));
            holder.distance.setVisibility(View.VISIBLE);
        } else {
            holder.distance.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {


            Intent intent;

            // ***** ADD THIS LINE *****
            if (job.jobId == null || job.jobId.isEmpty()) {
                Log.e(ADAPTER_TAG, "job_id is null");
                Toast.makeText(context, "job id is null", Toast.LENGTH_LONG).show();
                return;
            }
            else if (userRole == Role.EMPLOYER) {
                intent = new Intent(context, EmployerJobDetailsActivity.class);
            }
            else if (userRole == Role.EMPLOYEE) {
                intent = new Intent(context, JobDetailsActivity.class);
            }
            else {
                Log.e(ADAPTER_TAG, "job_id is null or empty for job titled: " + job.title);
                Toast.makeText(context, "Cannot open details: Job ID missing for this item.", Toast.LENGTH_LONG).show();
                return;
            }
            // ************************

            intent.putExtra("job_id", job.jobId);
            intent.putExtra("job_title", job.title);
            intent.putExtra("job_desc", job.description);
            intent.putExtra("job_category", job.category);
            intent.putExtra("job_location", job.locationName != null ? job.locationName : "Location not specified");
            intent.putExtra("job_duration", job.duration);

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return jobList != null ? jobList.size() : 0;
    }

    private float calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        Location location1 = new Location("");
        location1.setLatitude(lat1);
        location1.setLongitude(lon1);

        Location location2 = new Location("");
        location2.setLatitude(lat2);
        location2.setLongitude(lon2);

        return location2.distanceTo(location1) / 1000; // Convert to kilometers
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView title, category, duration, distance;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.jobTitle);
            category = itemView.findViewById(R.id.jobCategory);
            duration = itemView.findViewById(R.id.jobDuration);
            distance = itemView.findViewById(R.id.jobDistance);
        }
    }
}