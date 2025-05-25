package com.example.quickcash3130;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Registration extends AppCompatActivity {
    FirebaseDatabase db;
    FirebaseAuth fAuth;
    DatabaseReference dbRef;

    EditText usernameField;
    EditText emailField;
    EditText passwordField;
    EditText confirmPasswordField;
    Button signUpButton;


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

        // Firebase References
        db = FirebaseDatabase.getInstance();
        fAuth = FirebaseAuth.getInstance();

        // Fields References
        usernameField = findViewById(R.id.registrationUsernameInputField);
        emailField = findViewById(R.id.registrationEmailInputFieldField);
        passwordField = findViewById(R.id.registrationPasswordInputField);
        confirmPasswordField = findViewById(R.id.registrationConfirmPasswordInputField);
        signUpButton = findViewById(R.id.registrationSubmitBtn);

        // Handle signup form
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                userSignUp();
            }
        });
    }

    private void userSignUp(){
        checkInputFieldsValidity();
    }

    private void checkInputFieldsValidity() {
        String username = usernameField.getText().toString();
        String email = emailField.getText().toString();
        String password = passwordField.getText().toString();
        String confirmPassword = confirmPasswordField.getText().toString();

        if (!isValidUsername(username)) {
            usernameField.setError("Min 4 chars, Max 10, no special characters allowed.");
        };
        if (!isValidEmail(email)) {
            emailField.setError("Invalid Email");
        }
        if (!isValidPassword(password)) {
            passwordField.setError(
                    "Password must meet the following requirements:" +
                    "\n• Be at least 8 characters long " +
                    "\n• Include at least one lowercase letter" +
                    "\n• Include at least one uppercase letter" +
                    "\n• Include at least one digit (0-9)" +
                    "\n• Include at least one special character (e.g., @, $, !, %, *, ?, &)"
            );
        }
        if (!isPasswordMatching(password, confirmPassword)) {
            confirmPasswordField.setError("Passwords must match.");
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }

    private boolean isValidUsername(String username) {
        String specialChars = "!@#$%^&*()_+-=[]{};':\",./<>?";

        if (username.isBlank()) {
            return false;
        }

        // Checking for length requirements
        if (username.length() < 4 || username.length() > 10) {
            return false;
        }

        // Checking for Special Characters
        for (int i = 0; i < username.length(); i++) {
            char currentChar = username.charAt(i);
            if (specialChars.contains(String.valueOf(currentChar))){
                return false;
            }
        }

        return true;
    }

    private boolean isValidPassword(String password) {
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        Pattern pattern = Pattern.compile(passwordRegex);
        return pattern.matcher(password).matches();
    }

    private boolean isPasswordMatching(String password, String confirmPassword) {
        return password.equals(confirmPassword);
    }
}