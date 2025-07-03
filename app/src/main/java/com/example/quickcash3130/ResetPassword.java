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

import com.example.quickcash3130.controller.FirebaseManager;

public class ResetPassword extends AppCompatActivity {
    EditText enterEmailField;
    Button emailSubmitBtn;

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

        getViewElements();
        initEmailSubmitBtn();
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        enterEmailField = findViewById(R.id.resetPasswordEmail);
        emailSubmitBtn = findViewById(R.id.registrationSubmitBtn);
    }

    /**
     * method initializes the email submit button to validate email on click
     */
    private void initEmailSubmitBtn() {
        emailSubmitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userEmail = FirebaseManager.getInstance().getUserEmail();
                if (userEmail == null) {
                    Toast.makeText(ResetPassword.this, "Error: user not logged in", Toast.LENGTH_SHORT).show();
                    return;
                }

                String validateEmail = enterEmailField.getText().toString().trim();
                if (validateEmail.isEmpty()) {
                    Toast.makeText(ResetPassword.this, "Please enter a email", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!userEmail.equals(validateEmail)) {
                    Toast.makeText(ResetPassword.this, "Error: invalid email", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(ResetPassword.this, PasswordResetForm.class);
                // do not put the reset password form in history
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
            }
        });
    }
}