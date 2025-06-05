package com.example.quickcash3130;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class Dashboard extends AppCompatActivity{
    TextView dashboardText;
    Button employerBtn, employeeBtn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard);
        dashboardText = findViewById(R.id.textView3);
        employeeBtn = findViewById(R.id.find);
        employerBtn = findViewById(R.id.post);


    }
    void updateUi(Roles role){
       if(role == Roles.EMPLOYER){
           employerBtn.setVisibility(View.VISIBLE);
           employeeBtn.setVisibility(View.GONE);
           dashboardText.setText("Welcome, Employer!");
       } else if (role == Roles.EMPLOYEE) {
           employerBtn.setVisibility(View.GONE);
           employeeBtn.setVisibility(View.VISIBLE);
           dashboardText.setText("Welcome, Employee!");
       }
    }
}
