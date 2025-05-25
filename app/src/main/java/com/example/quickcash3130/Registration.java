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

        String username_result = isValidUsername(username);
        if (username_result != null) {
            usernameField.setError(username_result);
        };
        String email_result = isValidEmail(email);
        if (email_result != null) {
            emailField.setError(email_result);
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

    /**
     * Checks if the passed string is a valid email.
     * Returns either a null or a string.
     * If the result of this function <b>ISN'T NULL</b> then the passed value isn't valid.
     * @param   email The email being validated.
     * @return        Either null (which is good) or a string representing the error message.
     * @see RegistrationUnitTests#test_email_validation
     * @noinspection JavadocReference
     */
    public static String isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";
        Pattern pattern = Pattern.compile(emailRegex);
        if (!pattern.matcher(email).matches()) {
            return "Invalid Email!";
        }
        return null;
    }

    /**
     * Checks if the passed string is a valid username.
     * Returns either a null or a string.
     * If the result of this function <b>ISN'T NULL</b> then the passed value isn't valid.
     * @param   username The email being validated.
     * @return           Either null (which is good) or a string representing the error message.
     * @see RegistrationUnitTests#test_username_validation()
     * @noinspection JavadocReference
     */
    public static String isValidUsername(String username) {
        String specialChars = "!@#$%^&*()_+-=[]{};':\",./<>?";

        if (username.isBlank()) {
            return "Username can't be empty!";
        }

        // Checking for length requirements
        if (username.length() < 4 || username.length() > 10) {
            return String.format(
                "Invalid length of Username (%s characters). Username must be between 4-10 characters.",
                username.length()
            );
        }

        // Checking for Special Characters
        for (int i = 0; i < username.length(); i++) {
            char currentChar = username.charAt(i);
            if (specialChars.contains(String.valueOf(currentChar))){
                return String.format(
                    "Usernames can't contain special character (special character: '%s').",
                    currentChar
                );
            }
        }
        return null;
    }

    /**
     * Checks if the passed string is a valid username.
     * @param   password The email being validated.
     * @return           Returns true if the password is valid, false otherwise.
     * @see RegistrationUnitTests#test_password_validation()
     * @noinspection JavadocReference
     */
    public static boolean isValidPassword(String password) {
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        Pattern pattern = Pattern.compile(passwordRegex);
        return pattern.matcher(password).matches();
    }

    private boolean isPasswordMatching(String password, String confirmPassword) {
        // Some thought should be put into maybe hashing the passwords with some hashing library.
        // One of the better password hashing methods to use (a personal preference) is argon2.
        // [External Dependency](https://mvnrepository.com/artifact/de.mkammerer/argon2-jvm/2.1).
        // [Implementation](https://www.baeldung.com/java-argon2-hashing).
        // Though note that the implementation uses a different library than the one provided.
        return password.equals(confirmPassword);
    }
}