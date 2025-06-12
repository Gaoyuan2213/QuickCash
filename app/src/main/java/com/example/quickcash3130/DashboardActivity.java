package com.example.quickcash3130;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);


        String role = getIntent().getStringExtra("role");
        if(role!=null) {
            updateInterface(role);
        }
        loadUserRole();



    }

    public void loadUserRole() {
        Spinner spinner = findViewById(R.id.spinner);
        List<String> roles = new ArrayList<>();
        roles.add(Roles.EMPLOYEE.toString());
        roles.add(Roles.EMPLOYER.toString());
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, roles);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
        setupRoleSpinnerListener(spinner);

    }
    public void setupRoleSpinnerListener(Spinner role_Spinner){
        role_Spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedRole = parent.getItemAtPosition(position).toString();
                updateInterface(selectedRole);
                saveRole_Information(selectedRole);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional: handle nothing selected
            }
        });

    }
    public void updateInterface(String Selected){
        TextView welcomeTextView = findViewById(R.id.welcomeTextView);
        String message;
        message = "Welcome"+Selected;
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
        roleRef = database.getReference("roles");
        roleRef.setValue(role_name);

    }

}
