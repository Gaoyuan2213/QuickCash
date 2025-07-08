package com.example.quickcash3130;

import android.app.Activity; // Import Activity
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.quickcash3130.controller.FirebaseManager;


/**
 * This is the "top-level" of the settings page.
 */
public class SettingsActivity extends AppCompatActivity {

    private Button closeSettingsBtn;
    private Button logoutBtn;
    private RelativeLayout logoutConfirmationPopup;
    private Button logoutCancelBtn;
    private Button logoutConfirmBtn;
    private Button resetPasswordBtn;
    private Button switchRoleBtn; // New button for switching role

    private ActivityResultLauncher<Intent> roleSwitchLauncher; // Launcher for ConfirmEmailRoleSwitchActivity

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
        initSwitchRoleBtn(); // Initialize the new button

        // Launcher to get result back from ConfirmEmailRoleSwitchActivity
        roleSwitchLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // Role switch was successful in ConfirmEmailRoleSwitchActivity,
                        // now signal success back to DashboardActivity.
                        setResult(Activity.RESULT_OK); // This result is for DashboardActivity
                        finish(); // Close SettingsActivity and go back to Dashboard
                    }
                    // No need for an else here, if not RESULT_OK, just stay in settings or user cancelled
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        // if the user is not logged in, do not allow them to load this page, redirect to login page
        if (!FirebaseManager.getInstance().isLoggedIn()) {
            Toast.makeText(SettingsActivity.this, "Not logged in, redirecting", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            startActivity(intent);
        }
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        closeSettingsBtn = findViewById(R.id.closeSettingsBtn);
        logoutBtn = findViewById(R.id.logoutBtn); // Ensure this ID exists in your XML
        logoutConfirmationPopup = findViewById(R.id.logoutConfirmationPopup); // Ensure this ID exists
        logoutCancelBtn = findViewById(R.id.logoutCancelBtn); // Ensure this ID exists
        logoutConfirmBtn = findViewById(R.id.logoutConfirmBtn); // Ensure this ID exists
        resetPasswordBtn = findViewById(R.id.resetPasswordBtn); // Ensure this ID exists
        switchRoleBtn = findViewById(R.id.switchRoleBtn); // IMPORTANT: Add this ID to your activity_settings.xml
    }

    /**
     * method initializes the close settings button to close the settings page on click
     */
    private void initCloseSettingsBtn() {
        closeSettingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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

                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finishAffinity(); // Finishes this activity and all parent activities.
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

    // NEW METHOD to initialize the Switch Role Button
    private void initSwitchRoleBtn() {
        if (switchRoleBtn != null) {
            switchRoleBtn.setOnClickListener(v -> {
                Intent intent = new Intent(SettingsActivity.this, ConfirmEmailRoleSwitchActivity.class);
                roleSwitchLauncher.launch(intent); // Launch for result
            });
        }
    }
}