package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        roleTextView = findViewById(R.id.roleTextView);
        welcomeTextView = findViewById(R.id.welcomeTextView);
        settingsBtn = findViewById(R.id.settingsButton);

        setContentView(R.layout.activity_dashboard);

        ActivityResultLauncher<Intent> settingsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String selectedRole = result.getData().getStringExtra("role");

                        assert selectedRole != null;
                        updateInterface(selectedRole);
                    }
                }
        );
        Button settingsButton = findViewById(R.id.settingsButton);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            settingsLauncher.launch(intent);
        });

        String role = getIntent().getStringExtra("role");

        email = getIntent().getStringExtra("email");

        if (email == null) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        }

        assert email != null;
        if (role!=null) {
            updateInterface(role);
        }
        setLogOutListener();

        initSettingsBtn();

    }

    public void updateInterface(String Selected){
        saveRole_Information(Selected);
        TextView welcomeTextView = findViewById(R.id.welcomeTextView);
        String message;
        message = "Welcome,"+" your role is "+Selected+" your email is "+ email;
        if(Selected.equals(Role.EMPLOYEE.toString())){
            Button post_button = findViewById(R.id.Post);
            Button find_button = findViewById(R.id.Find);
            find_button.setVisibility(View.VISIBLE);
            post_button.setVisibility(View.GONE);
            welcomeTextView.setText(message);
        } else if (Selected.equals(Role.EMPLOYER.toString())) {
            Button find_button = findViewById(R.id.Find);
            Button post_button = findViewById(R.id.Post);
            find_button.setVisibility(View.GONE);
            post_button.setVisibility(View.VISIBLE);
            welcomeTextView.setText(message);
        }
    }
    public void saveRole_Information(String role_name){
        DatabaseReference roleRef;
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        String uid = getIntent().getStringExtra("uid");
        assert uid != null;
        roleRef = database.getReference("users").child(uid).child("roles").child("0");
        roleRef.setValue(role_name);

    }
    public void setLogOutListener(){
        Button logout = findViewById(R.id.logoutButton);
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        loadUserRole();
        initSettingsBtn();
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
                if (snapshot.exists()) {
                    String username = snapshot.child("username").getValue(String.class);
                    String role = snapshot.child("roles").child("0").getValue(String.class);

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
                } else {
                    Toast.makeText(DashboardActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DashboardActivity.this, "Failed to load user role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initSettingsBtn() {
        findViewById(R.id.settingsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), SettingsActivity.class);
                startActivity(intent);
            }
        });
    }
}
