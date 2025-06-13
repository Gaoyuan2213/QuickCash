package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;

import com.example.quickcash3130.Core.UserAttributes.Role;

public class SettingsActivity extends AppCompatActivity {

    private Button closeSettingsBtn;
    private Button logoutBtn;
    private RelativeLayout logoutConfirmationPopup;
    private Button logoutCancelBtn;
    private Button logoutConfirmBtn;
    private Button resetPasswordBtn;
    private RadioGroup role_choose;
    private FirebaseManager firebaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setFirebaseManager(new FirebaseManager());
        getViewElements();
        initCloseSettingsBtn();
        initLogoutBtn();
        set_radio_role_listener();
    }

    public void setFirebaseManager(FirebaseManager firebaseManager) {
        this.firebaseManager = firebaseManager;
    }

    private void getViewElements() {
        closeSettingsBtn = findViewById(R.id.closeSettingsBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        logoutConfirmationPopup = findViewById(R.id.logoutConfirmationPopup);
        logoutCancelBtn = findViewById(R.id.logoutCancelBtn);
        logoutConfirmBtn = findViewById(R.id.logoutConfirmBtn);
        resetPasswordBtn = findViewById(R.id.resetPasswordBtn);
    }

    private void initCloseSettingsBtn() {
        closeSettingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), DashboardActivity.class);
                SettingsActivity.this.startActivity(intent);
            }
        });
    }

    private void initLogoutBtn() {
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutConfirmationPopup.setVisibility(View.VISIBLE);
            }
        });

        initLogoutCancelBtn();
        initLogoutConfirmBtn();
    }

    private void initLogoutCancelBtn() {
        logoutCancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutConfirmationPopup.setVisibility(View.GONE);
            }
        });

        resetPasswordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), ResetPassword.class));
            }
        });
    }

    private void initLogoutConfirmBtn() {
        logoutConfirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                firebaseManager.signOut();
                Toast.makeText(SettingsActivity.this, R.string.logoutSuccessful, Toast.LENGTH_LONG).show();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                SettingsActivity.this.startActivity(intent);
            }
        });
    }
    public void set_radio_role_listener(){
        role_choose = findViewById(R.id.Roles);
        role_choose.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // checkedId is the ID of the RadioButton that is now checked
                if (checkedId == R.id.Employee_radio) {
                    // Employee selected
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("role", Role.EMPLOYEE.toString());
                    setResult(RESULT_OK,resultIntent);
                    finish();
                } else if (checkedId == R.id.Employer_radio) {
                    // Employer selected
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("role", Role.EMPLOYER.toString());
                    setResult(RESULT_OK,resultIntent);
                    finish();

                }
            }
        });

    }

}
