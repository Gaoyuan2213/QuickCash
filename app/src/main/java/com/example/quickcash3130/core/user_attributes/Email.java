package com.example.quickcash3130.core.user_attributes;

import android.widget.EditText;

import com.example.quickcash3130.core.rust_types.Result;

import java.util.regex.Pattern;

public class Email {
    /**
     * This is the string representation of the email address.
     */
    private String inner;

    /**
     * A constructor for the email.
     * This doesn't take any parameters to fit within the requirements of firebase.
     */
    public Email() {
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
    public String to_string() {
        return this.inner;
    }

    /**
     * Checks if the passed string is a valid email.
     * @param   email The email being validated.
     * @return        A result type with an error if it is invalid and the inner email if it is valid.
     * @see RegistrationUnitTests#test_email_validation
     * @noinspection JavadocReference
     */
    public static Result<Email> from_string(String email) {
        String trimmed_email = email.trim();
        String emailRegex = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^-]+@[a-zA-Z0-9.-]+$";
        Pattern pattern = Pattern.compile(emailRegex);
        if (pattern.matcher(trimmed_email).matches()) {
            Email constructed_email = new Email(trimmed_email);
            return Result.ok(constructed_email);
        }
        else {
            return Result.err(new RuntimeException("Invalid Email!"));
        }
    }

    /**
     * Tries to build an email object from the passed object.
     * @param inner The value being used to get the email.
     * @return        A result type with an error if it is invalid and the inner email if it is valid.
     * @see Email#from_string(String)
     */
    public static Result<Email> from_edit_text(EditText inner) {
        String message = inner.getText().toString();
        return Email.from_string(message);
    }

}
