package com.example.quickcash3130.core.user_attributes;

import android.widget.EditText;

import com.example.quickcash3130.core.rust_types.Result;

public class Username {

    private final String inner;

    private Username(String username) {
        this.inner = username.trim();
    }

    /**
     * Constructs a username from the passed string.
     * @param username The string representation of the username.
     * @return A result object representing if the username was created successfully.
     */
    public static Result<Username> from_string(String username) {

        String specialChars = "!@#$%^&*()_+-=[]{};':\",./<>?";

        // Checks for empty username
        if (username.isBlank()) {
            return Result.err(new RuntimeException("Username can't be empty!"));
        }

        // Checking for length requirements
        if (username.length() < 4 || username.length() > 10) {
            return Result.err(new RuntimeException(String.format(
                    "Invalid length of Username (%s characters). Username must be between 4-10 characters.",
                    username.length()
            )));
        }

        // Checking for Special Characters
        for (int i = 0; i < username.length(); i++) {
            char currentChar = username.charAt(i);
            if (specialChars.contains(String.valueOf(currentChar))){
                return Result.err(new RuntimeException(String.format(
                        "Usernames can't contain special character (special character: '%s').",
                        currentChar
                )));
            }
        }
        return Result.ok(new Username(username));

    }

    /**
     * Returns the inner username.
     * @return The username associated with the object.
     */
    public String to_string() {
        return this.inner;
    }

    /**
     * Tries to construct username from passed edit text value.
     * @param object The [`EditText`] being passed to construct the value
     * @return A result object with either a username or an error.
     */
    public static Result<Username> from_edit_text(EditText object) {
        String inner = object.getText().toString();
        return Username.from_string(inner);
    }

}
