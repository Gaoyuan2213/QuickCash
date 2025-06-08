package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class PasswordResetForm extends AppCompatActivity {
    EditText enterNewPassword;
    EditText enterNewPasswordConfirm;
    Button submitNewPassword;
    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password_confirm);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Field references
        enterNewPassword = findViewById(R.id.editTextTextPassword);
        enterNewPasswordConfirm = findViewById(R.id.editTextTextPassword3);
        submitNewPassword = findViewById(R.id.passwordConfirmButton);

        submitNewPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password = enterNewPassword.getText().toString().trim();
                String passwordConfirm = enterNewPasswordConfirm.getText().toString().trim();
                if (password.isEmpty()) {
                    Toast.makeText(PasswordResetForm.this, "Please enter a new password", Toast.LENGTH_SHORT).show();
                }
                else if (passwordConfirm.isEmpty()) {
                    Toast.makeText(PasswordResetForm.this, "Please confirm your new password", Toast.LENGTH_SHORT).show();
                }
                else if (!password.equals(passwordConfirm)) {
                    Toast.makeText(PasswordResetForm.this, "Passwords must match", Toast.LENGTH_SHORT).show();
                }
                else if (!Registration.isValidPassword(password)) {
                    Toast.makeText(PasswordResetForm.this, "Invalid new password", Toast.LENGTH_SHORT).show();
                }
                else {
                    FirebaseUser user = fAuth.getCurrentUser();
                    if (user != null) {
                        user.updatePassword(password).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Toast.makeText(PasswordResetForm.this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                            else {
                                Toast.makeText(PasswordResetForm.this, "Failed to update password", Toast.LENGTH_SHORT).show();
                            }
                            }
                        });
                    }
                    else {
                        Toast.makeText(PasswordResetForm.this, "User is not authenticated", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}
