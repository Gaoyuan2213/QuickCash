package com.example.quickcash3130;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    Button registerBtn;
    DatabaseReference userRef;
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


        handleNavigateToRegister();
        handleValidLoginInputs();
    }
    private void handleNavigateToRegister() {
        Intent intent = new Intent(this, Registration.class);
        registerBtn = findViewById(R.id.registerBtn);
        registerBtn.setOnClickListener(view -> startActivity(intent));
    }

    private void handleValidLoginInputs() {
        Button loginBtn = findViewById(R.id.loginBtn);
        loginBtn.setOnClickListener(view -> validateLoginInputs());
    }

    private void validateLoginInputs() {
        EditText emailInputField = findViewById(R.id.emailInputField);
        EditText passwordInputField = findViewById(R.id.passwordInputField);
        Result<Email> maybe_email = Email.fromEditText(emailInputField);
        Result<Password> maybe_password = Password.fromEditText(passwordInputField);

        if (maybe_email.isError()) {
            Toast.makeText(this, "Invalid Email: " + maybe_email.getError().getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        if (maybe_password.isError()) {
            Toast.makeText(this, "Invalid Password: " + maybe_password.getError().getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        Email email = maybe_email.unwrap();
        Password password = maybe_password.unwrap();

        FirebaseAuth.getInstance().signInWithEmailAndPassword(email.getInner(), password.getInner())
            .addOnCompleteListener(task -> {

                if (!task.isSuccessful()) {
                    String message = task.getException().getMessage();
                    Toast.makeText(MainActivity.this, "Login failed: " + message, Toast.LENGTH_SHORT).show();
                    return;
                }
                // Toast.makeText(MainActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getApplicationContext(), DashboardActivity.class); // User story 4
                String userid = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
                userRef = FirebaseDatabase.getInstance()
                    .getReference("users")
                    .child(userid);

                userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String email_string = snapshot.child("email").getValue(String.class);
                        String role_string = snapshot.child("roles").child("0").getValue(String.class);
                        String user_name = snapshot.child("username").getValue(String.class);
                        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();

                        editor.putString("uid", userid);
                        editor.putString("role", role_string);
                        editor.putString("email", email_string);
                        editor.putString("name",user_name);
                        editor.apply();

                        startActivity(intent);

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(MainActivity.this, "Failed to get role", Toast.LENGTH_SHORT).show();
                    }
                });

            });

    }
}
