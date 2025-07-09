package com.example.quickcash3130.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash3130.R;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.util.rusttype.Result;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Password;
import com.example.quickcash3130.controller.firebase.SignInManager;

/**
 * This is the main activity. This activity gets loaded when a user opens the application for the first time.
 */
public class MainActivity extends AppCompatActivity {

    EditText emailInputField;
    EditText passwordInputField;
    Button registerBtn;
    Button loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getViewElements();
        handleNavigateToRegister();
        handleValidLoginInputs();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // if user is already logged in, redirect to dashboard
        if (FirebaseManager.getInstance().isLoggedIn()) {
            Toast.makeText(MainActivity.this, "Already logged in, redirecting", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
        }
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        emailInputField = findViewById(R.id.emailInputField);
        passwordInputField = findViewById(R.id.passwordInputField);
        registerBtn = findViewById(R.id.registerBtn);
        loginBtn = findViewById(R.id.loginBtn);
    }

    /**
     * method initializes the register button to redirect to the registration page on click
     */
    private void handleNavigateToRegister() {
        Intent intent = new Intent(this, Registration.class);
        registerBtn.setOnClickListener(view -> startActivity(intent));
    }

    /**
     * method initializes the login button to commence the login process on click
     */
    private void handleValidLoginInputs() {
        loginBtn.setOnClickListener(view -> validateLoginInputs());
    }

    /**
     * method commences the login process by validating the inputs and if valid, signing the user in
     */
    private void validateLoginInputs() {
        Result<Email> maybeEmail = Email.fromEditText(emailInputField);
        Result<Password> maybePassword = Password.fromEditText(passwordInputField);

        if (maybeEmail.isError()) {
            Toast.makeText(MainActivity.this, maybeEmail.getError().getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        if (maybePassword.isError()) {
            Toast.makeText(MainActivity.this, maybePassword.getError().getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        Email email = maybeEmail.unwrap();
        Password password = maybePassword.unwrap();

        FirebaseManager.getInstance().signIn(email, password, new SignInManager.Callback() {
            @Override
            public void resolve() {
                Toast.makeText(MainActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                startActivity(intent);
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(MainActivity.this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
