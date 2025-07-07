package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.example.quickcash3130.controller.RegisterManager;

/**
 * This activity is the user registration form.
 */
public class Registration extends AppCompatActivity {
    EditText usernameField;
    EditText emailField;
    EditText passwordField;
    EditText confirmPasswordField;
    Button signUpButton;
    RadioButton employerRadioButton;
    RadioButton employeeRadioButton;

    final String TAG = "REGISTRATION";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getViewElements();
        initSignUpBtn();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // if the user is already logged in, redirect to dashboard
        if (FirebaseManager.getInstance().isLoggedIn()) {
            Toast.makeText(Registration.this, "Already logged in, redirecting", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Registration.this, DashboardActivity.class);
            startActivity(intent);
            return;
        }
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        usernameField = findViewById(R.id.registrationUsernameInputField);
        emailField = findViewById(R.id.resetPasswordEmail);
        passwordField = findViewById(R.id.registrationPasswordInputField);
        confirmPasswordField = findViewById(R.id.registrationConfirmPasswordInputField);
        signUpButton = findViewById(R.id.registrationSubmitBtn);
        employerRadioButton = findViewById(R.id.employerRadioBtn);
        employeeRadioButton = findViewById(R.id.employeeRadioButton);
    }

    /**
     * method initializes the sign up button to commence the registration process on click
     */
    private void initSignUpBtn() {
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptSignUp();
            }
        });
    }

    /**
     * Attempts to sign up the user.
     * Changes the UI if the sign-up wasn't successful.
     * */
    private void attemptSignUp() {
        Result<Email> maybeEmail = Email.fromEditText(emailField);
        Result<Password> maybePassword = Password.fromEditText(passwordField);
        Result<Username> maybeUsername = Username.fromEditText(usernameField);

        boolean isValid = true;

        if (maybeEmail.isError()) {
            emailField.setError(maybeEmail.getError().getMessage());
            isValid = false;
        }

        if (maybePassword.isError()) {
            passwordField.setError(maybePassword.getError().getMessage());
            isValid = false;
        }

        if (maybeUsername.isError()) {
            usernameField.setError(maybeUsername.getError().getMessage());
            isValid = false;
        }

        if (!isValid) { return; }

        Email email = maybeEmail.unwrap();
        Password password = maybePassword.unwrap();
        Username username = maybeUsername.unwrap();

        String confirmPassword = confirmPasswordField.getText().toString().trim();
        if (!password.validateOther(confirmPassword)) {
            confirmPasswordField.setError("Passwords must match.");
            isValid = false;
        }

        if (!isValid) { return; }

        // Get the selected role
        Role role;
        if (employerRadioButton.isChecked()) {
            role = Role.EMPLOYER;
        } else if (employeeRadioButton.isChecked()) {
            role = Role.EMPLOYEE;
        } else {
            role = Role.EMPLOYEE;
        }

        FirebaseManager.getInstance().register(email, password, username, role, new RegisterManager.Callback() {
            @Override
            public void resolve(User user) {
                Toast.makeText(Registration.this,"Account Created Successfully.", Toast.LENGTH_SHORT).show();
                // Navigate to Main Activity
                startActivity(new Intent(Registration.this, MainActivity.class));
                // Finish Registration Activity
                finish();
            }

            @Override
            public void reject(Exception e) {
                Log.e(TAG, "User w/ email failed to be created.", e);
                Toast.makeText(Registration.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}