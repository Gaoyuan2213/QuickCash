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
import androidx.annotation.Nullable; // Added for nullable listener
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.EmployerJobDetailsActivity;
import com.example.quickcash3130.view.JobDetailsActivity;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.R;
import com.example.quickcash3130.view.ViewOnMapsActivity;
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.google.android.gms.maps.model.LatLng;

import java.util.List;

/**
 * This adapter is responsible for displaying job data for a user.
 * It can also handle actions like editing a job if a listener is provided.
 */
public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    private final List<JobData> jobList;
    private final Context context;
    private static final String ADAPTER_TAG = "JobAdapter";
    private LatLng userLatLng;
    private final Role userRole;
    @Nullable // Listener can be null if not needed for the specific use case
    private JobItemActionsListener actionsListener;

    /**
     * Interface for handling actions on a job item, like editing.
     */
    public interface JobItemActionsListener {
        void onEditJobClicked(JobData job);
        // void onDeleteJobClicked(JobData job); // Future: if you add delete
    }

    /**
     * Constructor for basic display.
     */
    public JobAdapter(List<JobData> jobList, Context context, Role userRole) {
        this.jobList = jobList;
        this.context = context;
        this.userLatLng = null;
        this.userRole = userRole;
        this.actionsListener = null; // No actions listener by default
    }

    /**
     * * This method is a constructor for the JobAdapter including the location.
     *      * @param jobList    A list of the jobs for use in this adapter.
     *      * @param context    The android context to be passed to the adapter.
     *      * @param userRole   The role of the user associated with this adapter.
     *      * @param userLatLng The location of the user assocaited with this adapter.
     * Constructor for display with user location.
     */
    public JobAdapter(List<JobData> jobList, Context context, LatLng userLatLng, Role userRole) {
        this.jobList = jobList;
        this.context = context;
        this.userLatLng = userLatLng;
        this.userRole = userRole;
        this.actionsListener = null; // No actions listener by default
    }

    /**
     * Constructor for display with user location and actions (e.g., for employers managing jobs).
     *
     * @param jobList         A list of the jobs for use in this adapter.
     * @param context         The android context to be passed to the adapter.
     * @param userLatLng      The location of the user associated with this adapter (can be null).
     * @param userRole        The role of the user associated with this adapter.
     * @param actionsListener Listener for job item actions like edit/delete.
     */
    public JobAdapter(List<JobData> jobList, Context context, @Nullable LatLng userLatLng, Role userRole, @Nullable JobItemActionsListener actionsListener) {
        this.jobList = jobList;
        this.context = context;
        this.userLatLng = userLatLng;
        this.userRole = userRole;
        this.actionsListener = actionsListener;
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
        final JobData job = jobList.get(position); // Use final for use in lambda

        if (job == null) {
            Log.e(ADAPTER_TAG, "Job object is null at position: " + position);
            // Consider hiding the item or showing an error state in the ViewHolder
            holder.itemView.setVisibility(View.GONE);
            return;
        }
        holder.itemView.setVisibility(View.VISIBLE);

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

        // Handle item click for details view
        holder.itemView.setOnClickListener(v -> {
            if (job.getJobId() == null) {
                Log.e(ADAPTER_TAG, "job_id is null for job titled " + job.getTitle());
                Toast.makeText(context, "Cannot open details: Job ID is missing.", Toast.LENGTH_LONG).show();
                return;
            }

            Intent intent;
            if (userRole == Role.EMPLOYER) {
                // For employers, the main item click might still go to EmployerJobDetailsActivity
                // The "Edit" button will specifically handle editing.
                intent = new Intent(context, EmployerJobDetailsActivity.class);
            } else if (userRole == Role.EMPLOYEE) {
                intent = new Intent(context, JobDetailsActivity.class);
            } else {
                Log.e(ADAPTER_TAG, "User account role is invalid, authorization failed for details view.");
                Toast.makeText(context, "Cannot open details: User authorization failed.", Toast.LENGTH_LONG).show();
                return;
            }
            intent.putExtra("job", job); // Make sure JobData is Parcelable or Serializable
            context.startActivity(intent);
        });

        // Handle "View on Map" button
        if (jobLatLng != null && job.getLocation() != null) {
            holder.viewOnMapBtn.setVisibility(View.VISIBLE);
            holder.viewOnMapBtn.setOnClickListener(v -> {
                LocationData location = job.getLocation(); // Already checked jobLatLng, so location should be non-null
                Intent intent = new Intent(context, ViewOnMapsActivity.class);
                intent.putExtra("latitude", location.getLatitude());
                intent.putExtra("longitude", location.getLongitude());
                intent.putExtra("locationName", location.getName());
                context.startActivity(intent);
            });
        } else {
            holder.viewOnMapBtn.setVisibility(View.GONE);
        }


        // Handle "Edit" button visibility and action
        if (userRole == Role.EMPLOYER && actionsListener != null && holder.editButton != null) {
            holder.editButton.setVisibility(View.VISIBLE);
            holder.editButton.setOnClickListener(v -> actionsListener.onEditJobClicked(job));
        } else if (holder.editButton != null) {
            holder.editButton.setVisibility(View.GONE);
        }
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
        Button editButton; // Added Edit Button

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.jobTitle);
            category = itemView.findViewById(R.id.jobCategory);
            duration = itemView.findViewById(R.id.jobDuration);
            locationContainer = itemView.findViewById(R.id.jobLocationContainer);
            location = itemView.findViewById(R.id.jobLocation);
            distance = itemView.findViewById(R.id.jobDistance);
            viewOnMapBtn = itemView.findViewById(R.id.jobViewOnMapBtn);
            // Initialize editButton - Make sure you have a Button with this ID in your job_item.xml
            editButton = itemView.findViewById(R.id.jobEditBtn); // Ensure this ID exists in R.layout.job_item
        }
    }
}
