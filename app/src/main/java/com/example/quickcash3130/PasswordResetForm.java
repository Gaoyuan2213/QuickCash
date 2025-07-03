package com.example.quickcash3130;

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
import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.controller.SetPasswordManager;

public class PasswordResetForm extends AppCompatActivity {
    EditText enterNewPassword;
    EditText enterNewPasswordConfirm;
    Button submitNewPasswordBtn;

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

        getViewElements();
        initSubmitNewPasswordBtn();
    }

    /**
     * method initializes the local fields to the respective views on the activity
     */
    private void getViewElements() {
        enterNewPassword = findViewById(R.id.editTextTextPassword);
        enterNewPasswordConfirm = findViewById(R.id.editTextTextPassword3);
        submitNewPasswordBtn = findViewById(R.id.passwordConfirmButton);
    }

    /**
     * method initializes the submit new password button to change the user's password on click
     */
    private void initSubmitNewPasswordBtn() {
        submitNewPasswordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Result<Password> maybePassword = Password.fromEditText(enterNewPassword);
                if (maybePassword.isError()) {
                    Toast.makeText(PasswordResetForm.this, maybePassword.getError().getMessage(),  Toast.LENGTH_SHORT).show();
                    return;
                }
                Password password = maybePassword.unwrap();

                String passwordConfirm = enterNewPasswordConfirm.getText().toString().trim();
                if (!password.validateOther(passwordConfirm)) {
                    Toast.makeText(PasswordResetForm.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                FirebaseManager.getInstance().setPassword(password, new SetPasswordManager.Callback() {
                    @Override
                    public void resolve() {
                        Toast.makeText(PasswordResetForm.this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void reject(Exception e) {
                        Toast.makeText(PasswordResetForm.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
}