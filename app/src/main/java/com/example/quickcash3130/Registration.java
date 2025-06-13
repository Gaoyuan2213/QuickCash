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

import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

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
        db = FirebaseDatabase.getInstance("https://quick-cash-3130-default-rtdb.firebaseio.com/");
        fAuth = FirebaseAuth.getInstance();

        // Fields References
        usernameField = findViewById(R.id.registrationUsernameInputField);
        emailField = findViewById(R.id.resetPasswordEmail);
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

                        // If we can connect
                        if (!task.isSuccessful()) {
                            String message;

                            Exception e = task.getException();
                            if (e instanceof FirebaseAuthUserCollisionException) {
                                message = "Email already registered.";
                                emailField.requestFocus();
                            } else {
                                message = "Something went wrong.";
                            }
                            Toast.makeText(Registration.this, message, Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "User w/ email failed to be created.", e);
                            return;
                        }

                        FirebaseUser user = fAuth.getCurrentUser();

                        // If we can get the current user.
                        if (user == null) {
                            Log.e(TAG, "User w/ email failed to be created.");
                            Toast.makeText(Registration.this,"Something went wrong.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // If we can create the user in remote database.
                        Result<User> u = createUserMetadata(user);
                        if (u.isError()) {
                            Log.e(TAG, "Failed to create User!", u.getError());
                            Toast.makeText(Registration.this,"Something went wrong.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Here we have a user in the database.
                        Log.i(TAG, "New User w/ Email Created");
                        Toast.makeText(Registration.this,"Account Created Successfully.", Toast.LENGTH_SHORT).show();

                        // Navigate to Main Activity
                        startActivity(new Intent(Registration.this, MainActivity.class));

                        // Finish Registration Activity
                        finish();

                    }
                });
    }

    /**
     * Checks all fields in the registration page to see if they are valid.
     * @return A boolean representing if all the fields for the input were valid.
     */
    private boolean checkInputFieldsValidity() {
        Result<Username> username = Username.fromEditText(usernameField);
        Result<Email> email_res = Email.fromEditText(emailField);
        Result<Password> password = Password.fromEditText(passwordField);
        String confirmPassword = confirmPasswordField.getText().toString().trim();
        boolean isValid = true;

        if (username.isError()) {
            usernameField.setError(username.getError().getMessage());
            isValid = false;
        }

        if (email_res.isError()) {
            emailField.setError(email_res.getError().getMessage());
            isValid = false;
        }
        if (password.isError()) {
            passwordField.setError(password.getError().getMessage());
            isValid = false;
        }
        else if (!password.unwrap().validateOther(confirmPassword)) {
            confirmPasswordField.setError("Passwords must match.");
            isValid = false;
        }

        return isValid;

    }

    /**
     * Constructs user metadata from fields.
     * Crashes the program if this gets called and one of the values isn't set properly.
     * @param user The user the values are being added to.
     * @return The User ID from the newly created user.
     */
    private Result<User> createUserMetadata(FirebaseUser user) {

        String userId = user.getUid();

        Result<Username> maybe_username = Username.fromEditText(usernameField);
        Result<Email> maybe_email = Email.fromEditText(emailField);

        if (maybe_username.isError()) {
            return Result.err(maybe_username.getError());
        }
        if (maybe_email.isError()) {
            return Result.err(maybe_email.getError());
        }

        Role role;
        // Get the selected role
        if (employerRadioButton.isChecked()) {
            role = Role.EMPLOYER;
        } else if (employeeRadioButton.isChecked()) {
            role = Role.EMPLOYEE;
        } else {
            role = Role.EMPLOYEE;
        }

        User newUser = new User(
                userId,
                maybe_username.unwrap(),
                maybe_email.unwrap(),
                RoleList.fromRole(role)
        );
        DatabaseReference usersRef = db.getReference("users");
        Task<Void> t = usersRef.child(userId).setValue(newUser);

        if (t.isSuccessful()) {
            return Result.ok(newUser);
        }
        // // This is if the resulting value from \`setValue()\` shouldn't be null
        // // It may be the case this is intended behavior.
        // return Result.err(new RuntimeException("Failed to set value in the database!"));
        return Result.ok(newUser);
    }

}