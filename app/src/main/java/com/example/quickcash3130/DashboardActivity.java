package com.example.quickcash3130;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.Core.UserAttributes.Role;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


public class DashboardActivity extends AppCompatActivity {

    DatabaseReference userRef;
    String email;

    private TextView roleTextView;
    private TextView welcomeTextView;
    private Button settingsBtn;

    final String TAG = "DASHBOARD";
    private ActivityResultLauncher<Intent> launcher;

    @Override
    protected void onStart() {
        super.onStart();

        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "");

        saveRoleInformation(role);

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);



        setContentView(R.layout.activity_dashboard);
        roleTextView = findViewById(R.id.roleTextView);
        welcomeTextView = findViewById(R.id.welcomeTextView);
        settingsBtn = findViewById(R.id.settingsBtn);

        Button myJobsBtn = findViewById(R.id.myJobs);
        myJobsBtn.setVisibility(View.GONE);

        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                        String role = prefs.getString("role", "");
                        updateInterface(role);
                        Toast.makeText(this, "role-switch successful!", Toast.LENGTH_SHORT).show();

                    }
                }
        );

        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "");
        updateInterface(role);


        loadUserRole();
        initSettingsBtn();

    }

    public void updateInterface(String Selected){
        saveRoleInformation(Selected);
        TextView welcomeTextView = findViewById(R.id.welcomeTextView);
        String message;
        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String name = prefs.getString("name", "");
        message = " Welcome "+ name + " !";
        if(Selected.equals(Role.EMPLOYEE.toString())){
            Button post_button = findViewById(R.id.Post);
            Button find_button = findViewById(R.id.Find);
            find_button.setVisibility(View.VISIBLE);
            post_button.setVisibility(View.GONE);
            welcomeTextView.setText(message);

            find_button.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, FindJobsActivity.class);
                startActivity(intent);
            });

        } else if (Selected.equals(Role.EMPLOYER.toString())) {
            Button find_button = findViewById(R.id.Find);
            Button post_button = findViewById(R.id.Post);
            find_button.setVisibility(View.GONE);
            post_button.setVisibility(View.VISIBLE);
            welcomeTextView.setText(message);

            Button myJobsBtn = findViewById(R.id.myJobs);
            myJobsBtn.setVisibility(View.VISIBLE);

            post_button.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, PostJobActivity.class);
                startActivity(intent);
            });

            myJobsBtn.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, EmployerPostings.class);
                startActivity(intent);
            });
        }
    }
    public void saveRoleInformation(String role_name){

        if (role_name == null || role_name.isEmpty()) {
            Log.e(TAG, "Failed to set role information! Role isn't set!");
            return;
        }

        roleTextView = findViewById(R.id.roleTextView);
        roleTextView.setText(String.format("Your role is: %s", role_name));

        DatabaseReference roleRef;
        FirebaseDatabase database = FirebaseDatabase.getInstance();

        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String uid = prefs.getString("uid", null);

        assert uid != null;

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("role", role_name);

        roleRef = database.getReference("users").child(uid).child("roles").child("0");
        roleRef.setValue(role_name);
    }


    private void loadUserRole() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = user.getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(userId);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    return;
                }
                String username = snapshot.child("username").getValue(String.class);
                String role = snapshot.child("roles").child("0").getValue(String.class);

                welcomeTextView = findViewById(R.id.welcomeTextView);
                welcomeTextView.setText("Welcome, " + username + "!");

                roleTextView = findViewById(R.id.roleTextView);
                roleTextView.setText("Your role is: " + role);

                SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("role", role);

                // Optional: Dynamically show content
                if (role.equals("EMPLOYER")) {
                    // show employer-specific UI
                } else if (role.equals("EMPLOYEE")) {
                    // show employee-specific UI
                }

            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DashboardActivity.this, "Failed to load user role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initSettingsBtn() {
        findViewById(R.id.settingsBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
                launcher.launch(intent);
            }
        });
    }

}
