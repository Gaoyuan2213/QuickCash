package com.example.quickcash3130;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ResetPassword extends AppCompatActivity {
    EditText enterEmailField;
    Button emailSubmitBtn;
    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Field references
        enterEmailField = findViewById(R.id.resetPasswordEmail);
        emailSubmitBtn = findViewById(R.id.registrationSubmitBtn);
        fAuth = FirebaseAuth.getInstance();

        emailSubmitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = enterEmailField.getText().toString().trim();
                FirebaseUser currentUser = fAuth.getCurrentUser();
                if (email.isEmpty()) {
                    Toast.makeText(ResetPassword.this, "Please enter a email", Toast.LENGTH_SHORT).show();
                }
                else if (currentUser == null) {
                    Toast.makeText(ResetPassword.this, "Error: user not logged in", Toast.LENGTH_SHORT).show();
                }
                else {
                    String userEmail = currentUser.getEmail();
                    if (email.equals(userEmail)) {
                        Intent intent = new Intent(ResetPassword.this, PasswordResetForm.class);
                        // do not put the reset password form in history
                        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                        startActivity(intent);
                    }
                    else {
                        Toast.makeText(ResetPassword.this, "Error: invalid email", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}