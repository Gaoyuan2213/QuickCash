package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash3130.controller.FirebaseManager;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.controller.SetUserRoleManager;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private Button closeSettingsBtn;
    private Button logoutBtn;
    private RelativeLayout logoutConfirmationPopup;
    private Button logoutCancelBtn;
    private Button logoutConfirmBtn;
    private Button resetPasswordBtn;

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

        getViewElements();
        initCloseSettingsBtn();
        initLogoutBtn();
        initPasswordResetBtn();
        initRoleSelect();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // if the user is not logged in, do not allow them to load this page, redirect to login page
        if (!FirebaseManager.getInstance().isLoggedIn()) {
            Toast.makeText(SettingsActivity.this, "Not logged in, redirecting", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            startActivity(intent);
            return;
        }
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        closeSettingsBtn = findViewById(R.id.closeSettingsBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        logoutConfirmationPopup = findViewById(R.id.logoutConfirmationPopup);
        logoutCancelBtn = findViewById(R.id.logoutCancelBtn);
        logoutConfirmBtn = findViewById(R.id.logoutConfirmBtn);
        resetPasswordBtn = findViewById(R.id.resetPasswordBtn);
    }

    /**
     * method initializes the close settings button to close the settings page on click
     */
    private void initCloseSettingsBtn() {
        closeSettingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);
                SettingsActivity.this.startActivity(intent);
            }
        });
    }

    /**
     * method initializes the logout button to show a confirmation popup on click
     */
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

    /**
     * method initializes the logout cancel button to close the confirmation popup on click
     */
    private void initLogoutCancelBtn() {
        logoutCancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutConfirmationPopup.setVisibility(View.GONE);
            }
        });
    }

    /**
     * method initializes the logout confirm button to log out the user and redirect to the login page on click
     */
    private void initLogoutConfirmBtn() {
        logoutConfirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseManager.getInstance().signOut();
                Toast.makeText(SettingsActivity.this, R.string.logoutSuccessful, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                SettingsActivity.this.startActivity(intent);
            }
        });
    }

    /**
     * method initializes the password reset button to redirect to the reset password page on click
     */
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

    /**
     * method initializes the role select dropdown
     */
    private void initRoleSelect() {
        Spinner roleSpinner = findViewById(R.id.Select_role);
        List<String> roles = new ArrayList<>();
        roles.add("select your role");
        roles.add("EMPLOYEE");
        roles.add("EMPLOYER");
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, roles);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        roleSpinner.setAdapter(spinnerAdapter);
        roleListener(roleSpinner);
    }

    /**
     * method initializes the role select spinner functionality to switch roles on click
     * @param view the dropdown spinner with the role options
     */
    private void roleListener(Spinner view) {
        view.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedRole = parent.getItemAtPosition(position).toString();
                if (!selectedRole.equals("select your role")) {
                    Result<Role> maybeRole = Role.fromString(selectedRole);
                    if (maybeRole.isError()) {
                        Toast.makeText(SettingsActivity.this, "Invalid role selected", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Role role = maybeRole.unwrap();
                    FirebaseManager.getInstance().setUserRole(role, new SetUserRoleManager.Callback() {
                        @Override
                        public void resolve() {
                            finish();
                        }

                        @Override
                        public void reject(Exception e) {
                            Toast.makeText(SettingsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }
}
