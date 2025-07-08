package com.example.quickcash3130.Adapter;

import android.util.Log;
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

import com.example.quickcash3130.Core.JobApplication;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {

    private final List<JobApplication> applications;
    private final Context context;

    public ApplicationAdapter(List<JobApplication> applications, Context context) {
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
        JobApplication application = applications.get(position);
        holder.message.setText(application.getMessage());
        holder.employeeName.setText("Employee: " + application.getEmployeeName());

        holder.acceptBtn.setOnClickListener(v -> {
            updateApplicationStatus(application.getId(), "ACCEPTED");
        });

        holder.declineBtn.setOnClickListener(v -> {
            updateApplicationStatus(application.getId(), "DECLINED");
        });
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView message;
        TextView employeeName;
        Button acceptBtn;
        Button declineBtn;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            message = itemView.findViewById(R.id.application_message);
            employeeName = itemView.findViewById(R.id.employee_name_text);
            acceptBtn = itemView.findViewById(R.id.accept_button);
            declineBtn = itemView.findViewById(R.id.decline_button);
        }
    }

    private void updateApplicationStatus(String applicationId, String status) {
        Log.d("AA", applicationId);
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("job_applications")
                .child(applicationId)
                .child("status");

        ref.setValue(status).addOnSuccessListener(unused -> {
            Toast.makeText(context, "Application " + status.toLowerCase(), Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(context, "Failed to update application", Toast.LENGTH_SHORT).show();
        });
    }
}