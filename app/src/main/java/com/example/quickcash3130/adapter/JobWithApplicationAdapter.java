package com.example.quickcash3130.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.example.quickcash3130.model.ApplicationStatus;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.JobWithAppData;
import com.example.quickcash3130.R;
import com.example.quickcash3130.view.JobDetailsActivity;
import com.google.android.gms.maps.model.LatLng;

import java.util.List;

public class JobWithApplicationAdapter extends RecyclerView.Adapter<JobWithApplicationAdapter.JobViewHolder> {
    private final List<JobWithAppData> jobList;
    private final Context context;
    private static final String ADAPTER_TAG = "JobWithAppAdapter";
    private LatLng userLatLng;

    public JobWithApplicationAdapter(List<JobWithAppData> jobList, Context context) {
        this.jobList = jobList;
        this.context = context;
    }

    public void setUserLatLng(LatLng userLatLng) {
        this.userLatLng = userLatLng;
        // Consider calling notifyDataSetChanged() here if the distance display needs immediate update
        // However, it's generally better to let the Activity/Fragment manage when to refresh the whole list.
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.job_item, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        JobWithAppData jobWithApp = jobList.get(position);
        JobData job = jobWithApp.job;
        JobApplicationData application = jobWithApp.application;

        holder.title.setText(job.getTitle());
        holder.category.setText("Category: " + job.getCategory());
        holder.duration.setText("Duration: " + job.getDuration());
        LatLng jobLatLng = job.getLatLng();
        if (jobLatLng == null) {
            holder.locationContainer.setVisibility(View.GONE);
        } else {
            holder.locationContainer.setVisibility(View.VISIBLE);
            holder.location.setText("Location: " + job.getLocationName());
            if (userLatLng == null) {
                holder.distance.setVisibility(View.GONE);
            } else {
                holder.distance.setVisibility(View.VISIBLE);
                double distance = LocationConverterManager.calculateDistanceKm(userLatLng, jobLatLng);
                holder.distance.setText(String.format("Distance: %.1f km", distance));
            }
        }

        if (application == null) {
            holder.status.setVisibility(View.GONE);
            holder.markAsCompleteBtn.setVisibility(View.GONE);
        }
        else {
            holder.status.setVisibility(View.VISIBLE);
            holder.status.setText("Status: " + application.getStatus());
            if ("accepted".equalsIgnoreCase(application.getStatus())) {
                holder.markAsCompleteBtn.setVisibility(View.VISIBLE);

                if ("complete".equalsIgnoreCase(application.getStatus()) || "paid".equalsIgnoreCase(application.getStatus())) {
                    holder.markAsCompleteBtn.setEnabled(false);
                    holder.markAsCompleteBtn.setText("Completed");
                }
                else {
                    holder.markAsCompleteBtn.setEnabled(true);
                    holder.markAsCompleteBtn.setOnClickListener(v -> {
                        holder.markAsCompleteBtn.setEnabled(false);

                        FirebaseManager.getInstance().setApplicationStatus(application.getId(), ApplicationStatus.PAID, new JobApplicationsManager.SetCallback() {
                            @Override
                            public void resolve() {
                                holder.status.setText("Status: PAID");
                                holder.markAsCompleteBtn.setText("Completed");
                                holder.markAsCompleteBtn.setEnabled(false);

                                Toast.makeText(context, "Marked as complete", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void reject(@NonNull Exception e) {
                                Toast.makeText(context, "Failed to mark as complete: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    });
                }
            }
            else {
                holder.markAsCompleteBtn.setVisibility(View.GONE);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent;

            if (job.getJobId() == null) {
                Log.e(ADAPTER_TAG, "job_id is null for job titled " + job.getTitle());
                Toast.makeText(context, "job id is null", Toast.LENGTH_LONG).show();
                return;
            }
            intent = new Intent(context, JobDetailsActivity.class);
            intent.putExtra("job", job);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView category;
        TextView duration;
        TextView status;
        Button markAsCompleteBtn;
        LinearLayout locationContainer;
        TextView location;
        TextView distance;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.jobTitle);
            category = itemView.findViewById(R.id.jobCategory);
            duration = itemView.findViewById(R.id.jobDuration);
            status = itemView.findViewById(R.id.jobStatus);
            markAsCompleteBtn = itemView.findViewById(R.id.jobMarkCompleteBtn);
            locationContainer = itemView.findViewById(R.id.jobLocationContainer);
            location = itemView.findViewById(R.id.jobLocation);
            distance = itemView.findViewById(R.id.jobDistance);
        }
    }
}
