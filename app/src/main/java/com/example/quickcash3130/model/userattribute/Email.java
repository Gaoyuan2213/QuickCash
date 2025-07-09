package com.example.quickcash3130.model.userattribute;

import android.widget.EditText;

import androidx.annotation.NonNull;

import com.example.quickcash3130.util.rusttype.Result;

import java.util.regex.Pattern;

/**
 * This class represents an email that has already been checked for being valid.
 */
public class Email {
    /**
     * This is the string representation of the email address.
     */
    private @NonNull String inner;

    /**
     * A constructor for the email.
     * This doesn't take any parameters to fit within the requirements of firebase.
     */
    public Email() {
        this.inner = "";
    }

    /**
     * Constructs an email address object.
     * Trims the string before setting.
     * @param inner The string representation of the email address.
     */
    private Email(String inner) {
        this.inner = inner.trim();
    }

    /**
     * Gets the email as a string.
     * @return The email address as a string.
     */
    @Override
    public @NonNull String toString() {
        return this.inner;
    }

    /**
     * Returns the inner value of the class.
     */
    public @NonNull String getInner() {
        return this.inner;
    }

    /**
     * Tries to set the inner value of the class.
     * If the passed string is invalid, no change takes place.
     * @param inner  The string try to update the inner state to.
     */
    public void setInner(String inner) {
        // Maybe this method should be refactored in the future to return some boolean or such?
        Result<Email> e = Email.fromString(inner);
        if (e.isOk()) {
            this.inner = e.unwrap().getInner();
        }
    }

    /**
     * Checks if the passed string is a valid email.
     * @param   email The email being validated.
     * @return        A result type with an error if it is invalid and the inner email if it is valid.
     * @see RegistrationUnitTests#test_email_validation
     * @noinspection JavadocReference
     */
    public static Result<Email> fromString(String email) {

        if (email == null) {
            return Result.err(new RuntimeException("Supplied email is `null`!"));
        }

        String trimmedEmail = email.trim();
        String emailRegex = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]+$";
        Pattern pattern = Pattern.compile(emailRegex);
        if (pattern.matcher(trimmedEmail).matches()) {
            return Result.ok(new Email(trimmedEmail));
        }
        else {
            return Result.err(new RuntimeException("Invalid Email!"));
        }
    }

    /**
     * Tries to build an email object from the passed object.
     * @param inner The value being used to get the email.
     * @return        A result type with an error if it is invalid and the inner email if it is valid.
     * @see Email#fromString(String)
     */
    public static Result<Email> fromEditText(EditText inner) {
        String message = inner.getText().toString();
        return Email.fromString(message);
    }

}
