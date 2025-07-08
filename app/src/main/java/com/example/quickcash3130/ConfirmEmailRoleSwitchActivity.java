package com.example.quickcash3130;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Role; // Your Role enum
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.SetUserRoleManager;
import com.example.quickcash3130.controller.UserManager;

/**
 * This is the activity which is used to confirm the role switch for a user.
 * This is for after a user selects that they wish to change their role.
 */
public class ConfirmEmailRoleSwitchActivity extends AppCompatActivity {

    private static final String TAG = "ConfirmEmailRoleSwitch";
    private EditText emailConfirmEditText;
    private TextView instructionTextView;
    private Button confirmSwitchButton;
    private Button cancelSwitchButton;
    private User currentUser;
    private Role currentRole;
    private Role targetRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_email_role_switch);

        instructionTextView = findViewById(R.id.instructionTextView);
        emailConfirmEditText = findViewById(R.id.emailConfirmEditText);
        confirmSwitchButton = findViewById(R.id.confirmSwitchButton);
        cancelSwitchButton = findViewById(R.id.cancelSwitchButton);
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(User user) {
                // Get the current role passed from SettingsActivity
                currentUser = user;
                currentRole = user.getRole();
                if (currentRole == Role.EMPLOYEE) {
                    targetRole = Role.EMPLOYER;
                } else if (currentRole == Role.EMPLOYER) {
                    targetRole = Role.EMPLOYEE;
                }

                instructionTextView.setText("Enter your email to switch to " + targetRole.toString() + " role.");

                confirmSwitchButton.setOnClickListener(v -> attemptRoleSwitch());
                cancelSwitchButton.setOnClickListener(v -> finish());
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(ConfirmEmailRoleSwitchActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void attemptRoleSwitch() {
        String enteredEmail = emailConfirmEditText.getText().toString().trim();
        String actualUserEmail = currentUser.getEmail();

        if (enteredEmail.isEmpty()) {
            Toast.makeText(this, "Please enter your email.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (actualUserEmail == null) {
            Toast.makeText(this, "Could not retrieve your email. Try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (enteredEmail.trim().toLowerCase().equals(actualUserEmail.trim().toLowerCase())) {
            // Email matches, proceed with role switch
            updateRole(targetRole);
        } else {
            // Email does not match
            Toast.makeText(this, "Invalid email. Role switch cancelled.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateRole(Role role) {
        FirebaseManager.getInstance().setUserRole(role, new SetUserRoleManager.Callback() {
            @Override
            public void resolve() {
                Toast.makeText(ConfirmEmailRoleSwitchActivity.this, "Role switched to " + role.toString() + " successfully!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); // Signal success to DashboardActivity
                finish();
            }

            @Override
            public void reject(Exception e) {
                Log.e(TAG, "Failed to update role in Firebase: " + e.getMessage());
                Toast.makeText(ConfirmEmailRoleSwitchActivity.this, "Failed to switch role: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}