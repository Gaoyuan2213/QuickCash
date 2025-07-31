package com.example.quickcash3130.adapter;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Space;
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
import com.example.quickcash3130.view.DashboardActivity;
import com.example.quickcash3130.view.EmployerJobDetailsActivity;
import com.example.quickcash3130.view.MainActivity;
import com.example.quickcash3130.view.PayPalPaymentActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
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

        holder.buttonContainer.removeAllViews(); // clears all buttons

        // Here we are going to add all the buttons.

        // Initializes the styles.
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0.0f
        );
        LinearLayout.LayoutParams spaceParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );

        // We skipadding all buttons if the application is already paid
        if (application.getStatus().equals(ApplicationStatus.PAID.toString())) {
            return;
        }

        // Creates buttons and adds to `buttons` array list.
        ArrayList<Button> buttons = new ArrayList<>();
        Context themedContext = new ContextThemeWrapper(context, com.google.android.material.R.style.Theme_Material3_Light);

        MaterialButton acceptButton = new MaterialButton(themedContext);
        acceptButton.setLayoutParams(buttonParams);
        acceptButton.setText("Accept \u2705");
        acceptButton.setOnClickListener(v -> {
            ApplicationStatus newStatus = ApplicationStatus.ACCEPTED;
            if (application.getStatus().equals(newStatus.toString())) {
                return; // do nothing if the status didn't change.
            }
            updateApplicationStatus(application.getId(), newStatus);
            applications.remove(position);
            notifyItemRemoved(position);
        });
        if (ApplicationStatus.fromString(application.getStatus()).canAccept()) {
            buttons.add(acceptButton);
        }

        MaterialButton payButton = new MaterialButton(themedContext);
        payButton.setText("Pay \uD83D\uDCB8"); // Unicode for money emoji
        payButton.setLayoutParams(buttonParams);
        payButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, PayPalPaymentActivity.class);
            intent.putExtra("application", application);
            context.startActivity(intent);

            // Mark application as complete after payment
            updateApplicationStatus(application.getId(), ApplicationStatus.PAID);
        });
        // Only add the pay button if this is an accepted application.
        if (ApplicationStatus.fromString(application.getStatus()).canPay()) {
            buttons.add(payButton);
        }

        MaterialButton declineButton = new MaterialButton(themedContext);
        declineButton.setText("Decline \u274C");
        acceptButton.setLayoutParams(buttonParams);
        declineButton.setOnClickListener(v -> {
            ApplicationStatus newStatus = ApplicationStatus.DECLINED;
            if (application.getStatus().equals(newStatus.toString())) {
                return; // do nothing if the status didn't change.
            }
            updateApplicationStatus(application.getId(), newStatus);
            applications.remove(position);
            notifyItemRemoved(position);
        });
        if (ApplicationStatus.fromString(application.getStatus()).canDecline()) {
            buttons.add(declineButton);
        }

        MaterialButton rejectButton = new MaterialButton(themedContext);
        rejectButton.setText("Reject \u274C");
        acceptButton.setLayoutParams(buttonParams);
        rejectButton.setOnClickListener(v -> {
            ApplicationStatus newStatus = ApplicationStatus.ACCEPTED;
            if (application.getStatus().equals(newStatus.toString())) {
                return; // do nothing if the status didn't change.
            }
            updateApplicationStatus(application.getId(), newStatus);
            applications.remove(position);
            notifyItemRemoved(position);
        });
        if (ApplicationStatus.fromString(application.getStatus()).canReject()) {
            buttons.add(rejectButton);
        }

        // Adds the buttons and spaces.
        for (int i = 0; i < buttons.size(); i++) {
            Button btn = buttons.get(i);
            boolean isLast = (i == buttons.size() - 1);
            // Adds the button
            holder.buttonContainer.addView(btn);
            if (!isLast) {
                // Sets up the space between
                Space space = new Space(context);
                space.setLayoutParams(spaceParams);
                holder.buttonContainer.addView(space);
            }

        }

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
        LinearLayout buttonContainer;

        /**
         * Constructor for the View Holder
         * @param itemView the View that this holder represents.
         */
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            message = itemView.findViewById(R.id.application_message);
            employeeName = itemView.findViewById(R.id.employee_name_text);
            buttonContainer = itemView.findViewById(R.id.application_button_container);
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
