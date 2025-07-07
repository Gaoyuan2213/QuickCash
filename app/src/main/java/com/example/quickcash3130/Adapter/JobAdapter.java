package com.example.quickcash3130.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log; // Import Log
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast; // Import Toast for error handling

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.EmployerJobDetailsActivity;
import com.example.quickcash3130.JobDetailsActivity;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.R;
import com.example.quickcash3130.ViewOnMapsActivity;
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.google.android.gms.maps.model.LatLng;

import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    private final List<JobData> jobList;
    private final Context context;
    private static final String ADAPTER_TAG = "JobAdapter"; // For logging
    private LatLng userLatLng;
    private final Role userRole;

    public JobAdapter(List<JobData> jobList, Context context, Role userRole) {
        this.jobList = jobList;
        this.context = context;
        this.userLatLng = null;
        this.userRole = userRole;
    }

    public JobAdapter(List<JobData> jobList, Context context, LatLng userLatLng, Role userRole) {
        this.jobList = jobList;
        this.context = context;
        this.userLatLng = userLatLng;
        this.userRole = userRole;
    }

    /**
     * setter to update user latitude-longitude coordinate
     * @param userLatLng the latitude-longitude coordinate of the user
     */
    public void setUserLatLng(LatLng userLatLng) {
        this.userLatLng = userLatLng;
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

        // if the job location is not given, hide the location info section
        LatLng jobLatLng = job.getLatLng();
        if (jobLatLng == null) {
            holder.locationContainer.setVisibility(View.GONE);

        // if the job location is given, populate the location, view on map button, and distance if computable
        } else {
            holder.locationContainer.setVisibility(View.VISIBLE);

            // display the name of the location, or the lat-long coords if not given
            String locationName = job.locationName == null
                ? String.format("(%.2f, %.2f)", jobLatLng.latitude, jobLatLng.longitude)
                : job.locationName;
            holder.location.setText("Location: " + locationName);

            // if the user has not given their location, cannot compute distance so hide
            if (userLatLng == null) {
                holder.distance.setVisibility(View.GONE);

            // if the user has given location, compute distance and display
            } else {
                holder.distance.setVisibility(View.VISIBLE);
                double distance = LocationConverterManager.calculateDistanceKm(userLatLng, jobLatLng);
                holder.distance.setText(String.format("Distance: %.1f km", distance));
            }
        }

        // set the item to go to the job details page on click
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
            intent.putExtra("job_latitude", job.latitude);
            intent.putExtra("job_longitude", job.longitude);
            intent.putExtra("job_location", job.locationName != null ? job.locationName : "Location not specified");
            intent.putExtra("job_duration", job.duration);

            context.startActivity(intent);
        });

        // set the view on map button to go to the map page on click
        holder.viewOnMapBtn.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewOnMapsActivity.class);
            intent.putExtra("latitude", job.latitude);
            intent.putExtra("longitude", job.longitude);
            intent.putExtra("locationName", job.locationName);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return jobList != null ? jobList.size() : 0;
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView category;
        TextView duration;
        LinearLayout locationContainer;
        TextView location;
        TextView distance;
        Button viewOnMapBtn;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.jobTitle);
            category = itemView.findViewById(R.id.jobCategory);
            duration = itemView.findViewById(R.id.jobDuration);
            locationContainer = itemView.findViewById(R.id.jobLocationContainer);
            location = itemView.findViewById(R.id.jobLocation);
            distance = itemView.findViewById(R.id.jobDistance);
            viewOnMapBtn = itemView.findViewById(R.id.jobViewOnMapBtn);
        }
    }
}