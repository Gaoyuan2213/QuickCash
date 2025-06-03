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
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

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

        // Firebase References
        db = FirebaseDatabase.getInstance();
        fAuth = FirebaseAuth.getInstance();

        // Fields References
        usernameField = findViewById(R.id.registrationUsernameInputField);
        emailField = findViewById(R.id.editTextTextPassword2);
        passwordField = findViewById(R.id.registrationPasswordInputField);
        confirmPasswordField = findViewById(R.id.registrationConfirmPasswordInputField);
        signUpButton = findViewById(R.id.registrationSubmitBtn);
        employerRadioButton = findViewById(R.id.employerRadioBtn);
        employeeRadioButton = findViewById(R.id.employeeRadioButton);

        // Handle signup form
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
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (!checkInputFieldsValidity()) {
            return;
        }

        fAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        // If Registration Process Was Successful
                        if (task.isSuccessful()) {
                            Log.i(TAG, "[Success] New User w/ Email Created");
                            Toast.makeText(Registration.this,"Account Created Successfully.", Toast.LENGTH_SHORT).show();
                            FirebaseUser user = fAuth.getCurrentUser();
                            if (user != null) {
                                // Create User Metadata in Firebase Realtime Database
                                createUserMetadata(user);
                                // Navigate to Main Activity
                                startActivity(new Intent(Registration.this, MainActivity.class));
                                // Finish Registration Activity
                                finish();
                            } else {
                                Log.e(TAG, "[Fail] User w/ email failed to be created.");
                                Toast.makeText(Registration.this,"Something went wrong.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Exception e = task.getException();
                            if (e instanceof FirebaseAuthUserCollisionException) {
                                Toast.makeText(Registration.this,"Email already registered.", Toast.LENGTH_SHORT).show();
                                emailField.requestFocus();
                            } else {
                                // If Registration Process Failed
                                Log.e(TAG, "[Fail] User w/ email failed to be created.", task.getException());
                                Toast.makeText(Registration.this,"Something went wrong.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    /**
     * Checks all fields in the registration page to see if they are valid.
     * @return A boolean representing if all the fields for the input were valid.
     */
    private boolean checkInputFieldsValidity() {
        String username = usernameField.getText().toString().trim();
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();
        String confirmPassword = confirmPasswordField.getText().toString().trim();
        boolean isValid = true;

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
            isValid = false;
        }
        if (!isPasswordMatching(password, confirmPassword)) {
            confirmPasswordField.setError("Passwords must match.");
            isValid = false;
        }
        return isValid;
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
        return password.equals(confirmPassword);
    }

    private void createUserMetadata(FirebaseUser user) {
        String userId = user.getUid();
        String username = usernameField.getText().toString().trim();
        String email = emailField.getText().toString().trim();

        String role;
        // Get the selected role
        if (employerRadioButton.isChecked()) {
            role = String.valueOf(Roles.EMPLOYER);
        } else if (employeeRadioButton.isChecked()) {
            role = String.valueOf(Roles.EMPLOYEE);
        } else {
            role = String.valueOf(Roles.EMPLOYEE);
        }

        User newUser = new User(userId, username, email, role);
        DatabaseReference usersRef = db.getReference("users");
        usersRef.child(userId).setValue(newUser);

    }

}