package com.example.quickcash3130;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash3130.Core.FirebaseManager;

import com.example.quickcash3130.Core.UserAttributes.Role;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private Button closeSettingsBtn;
    private Button logoutBtn;
    private RelativeLayout logoutConfirmationPopup;
    private Button logoutCancelBtn;
    private Button logoutConfirmBtn;
    private Button resetPasswordBtn;
    private FirebaseManager firebaseManager;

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

        setFirebaseManager(new FirebaseManager());
        getViewElements();
        initCloseSettingsBtn();
        initLogoutBtn();
        initPasswordResetBtn();
        this.loadspinner();

    }

    public void setFirebaseManager(FirebaseManager firebaseManager) {
        this.firebaseManager = firebaseManager;
    }

    private void getViewElements() {
        closeSettingsBtn = findViewById(R.id.closeSettingsBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        logoutConfirmationPopup = findViewById(R.id.logoutConfirmationPopup);
        logoutCancelBtn = findViewById(R.id.logoutCancelBtn);
        logoutConfirmBtn = findViewById(R.id.logoutConfirmBtn);
        resetPasswordBtn = findViewById(R.id.resetPasswordBtn);
    }

    private void initCloseSettingsBtn() {
        closeSettingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);
                SettingsActivity.this.startActivity(intent);
            }
        });
    }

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

    private void initLogoutCancelBtn() {
        logoutCancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutConfirmationPopup.setVisibility(View.GONE);
            }
        });
    }

    private void initLogoutConfirmBtn() {
        logoutConfirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                firebaseManager.signOut();
                Toast.makeText(SettingsActivity.this, R.string.logoutSuccessful, Toast.LENGTH_LONG).show();
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                SettingsActivity.this.startActivity(intent);
            }
        });
    }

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


    private void loadspinner(){
        Spinner role_spinner = findViewById(R.id.Select_role);
        List<String> roles = new ArrayList<>();
        roles.add("select your role");
        roles.add("EMPLOYEE");
        roles.add("EMPLOYER");
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, roles);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        role_spinner.setAdapter(spinnerAdapter);
        role_listener(role_spinner);

    }
    private void role_listener(Spinner view){
        view.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = parent.getItemAtPosition(position).toString();
                if (!selectedItem.equals("select your role")) {
                    SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("role", selectedItem);
                    editor.apply();
                    Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);
                    setResult(RESULT_OK, intent);
                    finish();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }


}
