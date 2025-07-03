package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.controller.UserManager;


public class DashboardActivity extends AppCompatActivity {

    private TextView roleTextView;
    private TextView welcomeTextView;
    private Button settingsBtn;

    final String TAG = "DASHBOARD";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        getViewElements();
        initSettingsBtn();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // if the user is not logged in, do not allow them on this page, redirect to login page
        if (!FirebaseManager.getInstance().isLoggedIn()) {
            Toast.makeText(DashboardActivity.this, "Not logged in, redirecting", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            startActivity(intent);
            return;
        }

        loadUserInfo(); // reload the user info every time the page is returned to
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        roleTextView = findViewById(R.id.roleTextView);
        welcomeTextView = findViewById(R.id.welcomeTextView);
        settingsBtn = findViewById(R.id.settingsBtn);
    }

    /**
     * method loads the user role and username from the database to the screen
     */
    private void loadUserInfo() {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                String username = user.getUsername();
                String role = user.getRoles().get(0).toString();

                welcomeTextView = findViewById(R.id.welcomeTextView);
                welcomeTextView.setText("Welcome, " + username + "!");

                roleTextView = findViewById(R.id.roleTextView);
                roleTextView.setText("Your role is: " + role);

                // Optional: Dynamically show content
                if (role.equals("EMPLOYER")) {
                    // show employer-specific UI
                } else if (role.equals("EMPLOYEE")) {
                    // show employee-specific UI
                }
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(DashboardActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    /**
     * method initialized the settings button to redirect to the settings page on click
     */
    private void initSettingsBtn() {
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
                startActivity(intent);
            }
        });
    }
}
