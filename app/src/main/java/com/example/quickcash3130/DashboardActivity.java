package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DashboardActivity extends AppCompatActivity {

    DatabaseReference userRef;
    String email;

    private TextView roleTextView;
    private TextView welcomeTextView;
    private Button settingsBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
        assert email != null;
        if(role!=null) {
            updateInterface(role);
        }
        setLogOutListener();

        roleTextView = findViewById(R.id.roleTextView);
        welcomeTextView = findViewById(R.id.welcomeTextView);
        settingsBtn = findViewById(R.id.settingsBtn);


        loadUserRole();
        initSettingsBtn();
    }


    public void updateInterface(String Selected){
        saveRole_Information(Selected);
        TextView welcomeTextView = findViewById(R.id.welcomeTextView);
        String message;
        message = "Welcome,"+" your role is "+Selected+" your email is "+ email;
        if(Selected.equals(Roles.EMPLOYEE.toString())){
            Button post_button = findViewById(R.id.Post);
            Button find_button = findViewById(R.id.Find);
            find_button.setVisibility(View.VISIBLE);
            post_button.setVisibility(View.GONE);
            welcomeTextView.setText(message);
        } else if (Selected.equals(Roles.EMPLOYER.toString())) {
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
                Intent intent = new Intent(DashboardActivity.this,MainActivity.class);
                startActivity(intent);

            }
        });
    }

    private void initSettingsBtn() {
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), SettingsActivity.class);
                startActivity(intent);
            }
        });
    }
}
