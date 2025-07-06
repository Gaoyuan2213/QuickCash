package com.example.quickcash3130.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log; // Import Log
import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast; // Import Toast for error handling

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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

    public JobAdapter(List<JobData> jobList, Context context) {
        this.jobList = jobList;
        this.context = context;
        this.userLatLng = null;
    }

    public JobAdapter(List<JobData> jobList, Context context, LatLng userLatLng) {
        this.jobList = jobList;
        this.context = context;
        this.userLatLng = userLatLng;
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

        // Show distance if user location is available and job has location
        LatLng jobLatLng = job.getLatLng();
        if (userLatLng != null && jobLatLng != null) {
            double distance = LocationConverterManager.calculateDistance(userLatLng, jobLatLng);
            holder.distance.setText(String.format("Distance: %.1f km", distance));
            holder.distance.setVisibility(View.VISIBLE);
            holder.viewOnMap.setVisibility(View.VISIBLE);
        } else {
            holder.distance.setVisibility(View.GONE);
            holder.viewOnMap.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, JobDetailsActivity.class);

            // ***** ADD THIS LINE *****
            if (job.jobId != null && !job.jobId.isEmpty()) {
                intent.putExtra("job_id", job.jobId);
                Log.d(ADAPTER_TAG, "Passing job_id: " + job.jobId + " for title: " + job.title);
            } else {
                Log.e(ADAPTER_TAG, "job_id is null or empty for job titled: " + job.title);
                Toast.makeText(context, "Cannot open details: Job ID missing for this item.", Toast.LENGTH_LONG).show();
                return;
            }
            // ************************

            intent.putExtra("job_title", job.title);
            intent.putExtra("job_desc", job.description);
            intent.putExtra("job_category", job.category);
            intent.putExtra("job_latitude", job.latitude);
            intent.putExtra("job_longitude", job.longitude);
            intent.putExtra("job_location", job.locationName != null ? job.locationName : "Location not specified");
            intent.putExtra("job_duration", job.duration);

            context.startActivity(intent);
        });

        holder.viewOnMap.setOnClickListener(v -> {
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
        TextView distance;
        Button viewOnMap;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.jobTitle);
            category = itemView.findViewById(R.id.jobCategory);
            duration = itemView.findViewById(R.id.jobDuration);
            distance = itemView.findViewById(R.id.jobDistance);
            viewOnMap = itemView.findViewById(R.id.jobViewOnMapBtn);
        }
    }
}