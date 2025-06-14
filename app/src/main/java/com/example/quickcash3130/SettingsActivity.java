package com.example.quickcash3130;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash3130.Core.FirebaseManager;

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
        initPasswordResetBtn();
        setRadioRoleListener();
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
                Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);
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
    }

    private void initLogoutConfirmBtn() {
        logoutConfirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                firebaseManager.signOut();
                Toast.makeText(SettingsActivity.this, R.string.logoutSuccessful, Toast.LENGTH_LONG).show();
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                SettingsActivity.this.startActivity(intent);
            }
        });
    }

    private void initPasswordResetBtn() {
        resetPasswordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, ResetPassword.class);
                // do not put the reset password form in history
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
            }
        });
    }

    public void setRadioRoleListener(){
        role_choose = findViewById(R.id.Roles);
        role_choose.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // checkedId is the ID of the RadioButton that is now checked
                Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);

                // Sets the role
                String role = null;
                if (checkedId == R.id.Employee_radio) {
                    // Employee selected
                    role = Role.EMPLOYEE.toString();
                } else if (checkedId == R.id.Employer_radio) {
                    role = Role.EMPLOYER.toString();
                }

                intent.putExtra("role", role);

                SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("role", role);
                editor.apply();

                setResult(RESULT_OK, intent);

                Toast.makeText(
                    SettingsActivity.this,
                        String.format("Switched role to %s", role),
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            }
        });

    }

}
