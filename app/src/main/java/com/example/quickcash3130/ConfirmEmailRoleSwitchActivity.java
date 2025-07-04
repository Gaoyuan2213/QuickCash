package com.example.quickcash3130;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.Core.UserAttributes.Role; // Your Role enum
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ConfirmEmailRoleSwitchActivity extends AppCompatActivity {

    private static final String TAG = "ConfirmEmailRoleSwitch";
    private EditText emailConfirmEditText;
    private TextView instructionTextView;
    private Button confirmSwitchButton, cancelSwitchButton;

    private String currentRoleString;
    private String targetRoleString;
    private FirebaseUser firebaseUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_email_role_switch);

        instructionTextView = findViewById(R.id.instructionTextView);
        emailConfirmEditText = findViewById(R.id.emailConfirmEditText);
        confirmSwitchButton = findViewById(R.id.confirmSwitchButton);
        cancelSwitchButton = findViewById(R.id.cancelSwitchButton);

        firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser == null) {
            Toast.makeText(this, "User not authenticated.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Get the current role passed from SettingsActivity
        currentRoleString = getIntent().getStringExtra("CURRENT_ROLE");
        if (currentRoleString == null || currentRoleString.isEmpty()) {
            Toast.makeText(this, "Error: Current role not provided.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Determine target role
        if (currentRoleString.equals(Role.EMPLOYEE.toString())) {
            targetRoleString = Role.EMPLOYER.toString();
        } else if (currentRoleString.equals(Role.EMPLOYER.toString())) {
            targetRoleString = Role.EMPLOYEE.toString();
        } else {
            Toast.makeText(this, "Error: Invalid current role.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        instructionTextView.setText("Enter your email to switch to " + targetRoleString + " role.");

        confirmSwitchButton.setOnClickListener(v -> attemptRoleSwitch());
        cancelSwitchButton.setOnClickListener(v -> finish());
    }

    private void attemptRoleSwitch() {
        String enteredEmail = emailConfirmEditText.getText().toString().trim();
        String actualUserEmail = firebaseUser.getEmail();

        if (enteredEmail.isEmpty()) {
            Toast.makeText(this, "Please enter your email.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (actualUserEmail == null) {
            Toast.makeText(this, "Could not retrieve your email. Try again.", Toast.LENGTH_LONG).show();
            return;
        }

        if (enteredEmail.toLowerCase().equals(actualUserEmail.toLowerCase())) {
            // Email matches, proceed with role switch
            updateRoleInFirebaseAndPrefs(targetRoleString);
        } else {
            // Email does not match
            Toast.makeText(this, "Invalid email. Role switch cancelled.", Toast.LENGTH_LONG).show();
        }
    }

    private void updateRoleInFirebaseAndPrefs(String newRole) {
        String uid = firebaseUser.getUid();
        DatabaseReference roleRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("roles")
                .child("0"); // Assuming role is stored at index 0

        roleRef.setValue(newRole)
                .addOnSuccessListener(aVoid -> {
                    // Update SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("role", newRole);
                    editor.apply();

                    Toast.makeText(this, "Role switched to " + newRole + " successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK); // Signal success to DashboardActivity
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update role in Firebase: " + e.getMessage());
                    Toast.makeText(this, "Failed to switch role: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}