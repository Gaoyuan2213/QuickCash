package com.example.quickcash3130;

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

import com.example.quickcash3130.Core.FirebaseManager;
import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;

public class MainActivity extends AppCompatActivity {

    Button registerBtn;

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
        Result<Email> maybeEmail = Email.fromEditText(emailInputField);
        Result<Password> maybePassword = Password.fromEditText(passwordInputField);

        FirebaseManager.getInstance().signIn(maybeEmail, maybePassword, new FirebaseManager.SignInCallback() {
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
