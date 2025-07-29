package com.example.quickcash3130.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.content.Context;
import android.widget.Toast;

import com.example.quickcash3130.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash3130.model.ApplicationStatus;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;

import java.util.List;

/**
 * This is the adapter for viewing applications from the perspective of an employer.
 */
public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {

    private final List<JobApplicationData> applications;
    private final Context context;

    /**
     * Constructor for the application adapter.
     * @param applications  A list of the applicatons to be added to this adapter.
     * @param context       The android context to be passed to the adapter.
     */
    public ApplicationAdapter(List<JobApplicationData> applications, Context context) {
        this.applications = applications;
        this.context = context;
    }

    @NonNull
    @Override
    public ApplicationAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.application_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobApplicationData application = applications.get(position);
        holder.message.setText(application.getMessage());
        holder.employeeName.setText("Employee: " + application.getEmployeeName());

        holder.acceptBtn.setOnClickListener(v -> {
            updateApplicationStatus(application.getId(), ApplicationStatus.ACCEPTED);
            applications.remove(position);
            notifyItemRemoved(position);
        });

        holder.declineBtn.setOnClickListener(v -> {
            updateApplicationStatus(application.getId(), ApplicationStatus.DECLINED);
            applications.remove(position);
            notifyItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    /**
     * This class stores the views for each item within the adapter.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView message;
        TextView employeeName;
        Button acceptBtn;
        Button declineBtn;

        /**
         * Constructor for the View Holder
         * @param itemView the View that this holder represents.
         */
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            message = itemView.findViewById(R.id.application_message);
            employeeName = itemView.findViewById(R.id.employee_name_text);
            acceptBtn = itemView.findViewById(R.id.accept_button);
            declineBtn = itemView.findViewById(R.id.decline_button);
        }
    }

    /**
     * Updates the database to reflect the values from the application.
     * @param applicationId  The ID of the application
     * @param status         The status.
     */
    private void updateApplicationStatus(String applicationId, ApplicationStatus status) {
        FirebaseManager.getInstance().setApplicationStatus(applicationId, status, new JobApplicationsManager.SetCallback() {
            @Override
            public void resolve() {
                Toast.makeText(context, "Application " + status.toString().toLowerCase(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(context, "Failed to update application", Toast.LENGTH_SHORT).show();
            }
        });
    }
}