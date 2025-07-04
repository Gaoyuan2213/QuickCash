package com.example.quickcash3130;

import android.app.Activity; // Import Activity
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
// import android.util.Log; // Optional: for debugging
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
// Remove EdgeToEdge and related Core imports if not strictly needed for this simplified settings page
// import androidx.core.graphics.Insets;
// import androidx.core.view.ViewCompat;
// import androidx.core.view.WindowInsetsCompat;

// Remove FirebaseManager if logout is handled directly via FirebaseAuth
// import com.example.quickcash3130.Core.FirebaseManager;
import com.google.firebase.auth.FirebaseAuth; // Import FirebaseAuth

// Remove Role enum and Spinner related imports
// import com.example.quickcash3130.Core.UserAttributes.Role;
// import java.util.ArrayList;
// import java.util.List;
// import android.widget.AdapterView;
// import android.widget.ArrayAdapter;
// import android.widget.Spinner;


public class SettingsActivity extends AppCompatActivity {

    private Button closeSettingsBtn;
    private Button logoutBtn;
    private RelativeLayout logoutConfirmationPopup;
    private Button logoutCancelBtn;
    private Button logoutConfirmBtn;
    private Button resetPasswordBtn;
    private Button switchRoleBtn; // New button for switching role

    // private FirebaseManager firebaseManager; // Replaced with direct FirebaseAuth

    private ActivityResultLauncher<Intent> roleSwitchLauncher; // Launcher for ConfirmEmailRoleSwitchActivity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this); // Can be removed if not desired for this simpler layout
        setContentView(R.layout.activity_settings); // Make sure this layout has the new switchRoleBtn
        /*
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        */

        // setFirebaseManager(new FirebaseManager()); // Replaced
        getViewElements();
        initCloseSettingsBtn();
        initLogoutBtn();
        initPasswordResetBtn();
        initSwitchRoleBtn(); // Initialize the new button

        // this.loadspinner(); // REMOVE THIS LINE AND THE loadspinner() and role_listener() methods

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

    /*
    public void setFirebaseManager(FirebaseManager firebaseManager) { // No longer needed
        this.firebaseManager = firebaseManager;
    }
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

    private void initCloseSettingsBtn() {
        closeSettingsBtn.setOnClickListener(v -> {
            // setResult(Activity.RESULT_CANCELED); // Inform Dashboard no change that requires immediate update
            finish(); // Simply finish and go back to Dashboard
        });
    }

    private void initLogoutBtn() {
        // Ensure logoutBtn is not null
        if (logoutBtn != null && logoutConfirmationPopup != null) {
            logoutBtn.setOnClickListener(v -> logoutConfirmationPopup.setVisibility(View.VISIBLE));
            initLogoutCancelBtn();
            initLogoutConfirmBtn();
        }
    }

    private void initLogoutCancelBtn() {
        if (logoutCancelBtn != null && logoutConfirmationPopup != null) {
            logoutCancelBtn.setOnClickListener(v -> logoutConfirmationPopup.setVisibility(View.GONE));
        }
    }

    private void initLogoutConfirmBtn() {
        if (logoutConfirmBtn != null) {
            logoutConfirmBtn.setOnClickListener(v -> {
                FirebaseAuth.getInstance().signOut(); // Use FirebaseAuth directly

                // Clear SharedPreferences on logout
                SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.clear();
                editor.apply();

                Toast.makeText(SettingsActivity.this, "Logged out successfully", Toast.LENGTH_LONG).show(); // Use string resource if available

                // ***** THIS IS THE CORRECTED LINE *****
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);

                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finishAffinity(); // Finishes this activity and all parent activities.
            });
        }
    }

    private void initPasswordResetBtn() {
        if (resetPasswordBtn != null) {
            resetPasswordBtn.setOnClickListener(v -> {
                Intent intent = new Intent(SettingsActivity.this, ResetPassword.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
            });
        }
    }

    // NEW METHOD to initialize the Switch Role Button
    private void initSwitchRoleBtn() {
        if (switchRoleBtn != null) {
            switchRoleBtn.setOnClickListener(v -> {
                SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
                String currentRole = prefs.getString("role", ""); // Get current role

                if (currentRole.isEmpty()) {
                    Toast.makeText(this, "Could not determine current role.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(SettingsActivity.this, ConfirmEmailRoleSwitchActivity.class);
                intent.putExtra("CURRENT_ROLE", currentRole); // Pass current role to the confirmation activity
                roleSwitchLauncher.launch(intent); // Launch for result
            });
        }
    }

    // REMOVE loadspinner() method
    /*
    private void loadspinner(){
        // ... entire method content removed ...
    }
    */

    // REMOVE role_listener() method
    /*
    private void role_listener(Spinner view){
        // ... entire method content removed ...
    }
    */
}