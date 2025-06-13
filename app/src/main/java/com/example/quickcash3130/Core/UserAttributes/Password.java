package com.example.quickcash3130.Core.UserAttributes;

import android.widget.EditText;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;

import java.util.regex.Pattern;

public class Password {

    private final @NonNull String inner;

    private Password(@NonNull String password) {
        this.inner = password.trim();
    }

    /**
     * Constructs a password from the supplied string.
     * This is the function to use if you want to also hash the password.
     * @return The construct password
     */
    public static Result<Password> fromString(@NonNull String password) {

        String trimmed_password = password.trim();

        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        Pattern pattern = Pattern.compile(passwordRegex);
        if (pattern.matcher(trimmed_password).matches()) {
            return Result.ok(new Password(trimmed_password));
        }
        else {
            return Result.err(new RuntimeException(
                "Password must meet the following requirements:" +
                    "\n• Be at least 8 characters long " +
                    "\n• Include at least one lowercase letter" +
                    "\n• Include at least one uppercase letter" +
                    "\n• Include at least one digit (0-9)" +
                    "\n• Include at least one special character (e.g., @, $, !, %, *, ?, &)"
            ));
        }

    }

    /**
     * Method for constructing a password purely from the hash.
     * This should ONLY BE USED to construct a password directly from a hash.
     * I will be personally disappointed if you use this on a plaintext password.
     * And also we might catch some law-suits.
     *  - MGMNT
     * @param password_hash The password hash.
     * @return A Constructed password object.
     */
    public static Password fromHash(@NonNull String password_hash) {
        return new Password(password_hash);
    }

    /**
     * Returns the inner hashed password.
     * @return The hashed password text.
     */
    public @NonNull String toString() {
        return this.inner;
    }

    public @NonNull String getInner() {
        return this.inner;
    }

    /**
     * Function for validating a "verification password".
     * @param other_password The other password.
     * @return True or false depending of if the passwords match.
     */
    public boolean validateOther(Password other_password) {
        // Returns if they equal.
        return (other_password.inner.equals(this.inner));
    }

    /**
     * Function for validating a "verification password".
     * @param other_password The other un-hashed password.
     * @return True or false depending of if the passwords match.
     */
    public boolean validateOther(@NonNull String other_password) {
        // This function may be changed to allow for the other password to either be hashed or not.
        // This would mean passing the validation with either.
        Result<Password> other_as_password = Password.fromString(other_password);
        if (other_as_password.isError()) {
            return false;
        }
        Password other_as_validated_password = other_as_password.unwrap();

        // Returns if they equal.
        // I'm not calling the operator over-written method here because I don't want to
        // accidentally do a recursion in the future.
        return (other_as_validated_password.inner.equals(this.inner));
    }

    /**
     * Constructs password from the supplied edit text.
     * @param component This is the component the password is being built from.
     * @return The constructed password.
     */
    public static Result<Password> fromEditText(EditText component) {
        String inner = component.getText().toString();
        return Password.fromString(inner);
    }

}