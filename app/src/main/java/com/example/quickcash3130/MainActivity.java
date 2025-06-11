package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash3130.core.rust_types.Result;
import com.example.quickcash3130.core.user_attributes.Password;
import com.example.quickcash3130.core.user_attributes.Username;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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
        EditText usernameInputField = findViewById(R.id.usernameInputField);
        EditText passwordInputField = findViewById(R.id.passwordInputField);
        Result<Username> username = Username.from_edit_text(usernameInputField);
        Result<Password> password = Password.from_edit_text(passwordInputField);

        if (username.isError()) {
            Toast.makeText(this, "Invalid Username: " + username.getError().getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isError()) {
            Toast.makeText(this, "Invalid Password: " + password.getError().getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseAuth.getInstance().signInWithEmailAndPassword(username.unwrap().to_string(), password.unwrap().to_string())
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, DashboardActivity.class); // User story 4
                        String userid = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
                        userRef = FirebaseDatabase.getInstance()
                                .getReference("users")
                                .child(userid);

                        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot snapshot) {
                                String Email = snapshot.child("email").getValue(String.class);
                                String role = snapshot.child("roles").child("0").getValue(String.class);

                                Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                                intent.putExtra("role", role);
                                intent.putExtra("email",Email);
                                intent.putExtra("uid",userid);
                                startActivity(intent);
                                finish();
                            }

                            @Override
                            public void onCancelled(DatabaseError error) {
                                Toast.makeText(MainActivity.this, "Failed to get role", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        String message = task.getException().getMessage();
                        Toast.makeText(MainActivity.this, "Login failed: " + message, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}