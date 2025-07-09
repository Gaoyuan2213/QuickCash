package com.example.quickcash3130.model.userattribute;

import android.widget.EditText;

import com.example.quickcash3130.util.rusttype.Result;

/**
 * This class represents a checked username generally refers to the username of a user.
 */
public final class Username {

    private final String inner;

    private Username(String username) {
        this.inner = username.trim();
    }

    /**
     * Constructs a username from the passed string.
     * @param username The string representation of the username.
     * @return A result object representing if the username was created successfully.
     */
    public static Result<Username> fromString(String username) {

        if (username == null) {
            return Result.err(new RuntimeException("Supplied username is `null`!"));
        }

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
    @Override
    public String toString() {
        return this.inner;
    }

    /**
     * Returns the inner value of the class.
     */
    public String getInner() {
        return this.inner;
    }

    /**
     * Tries to construct username from passed edit text value.
     * @param object The [`EditText`] being passed to construct the value
     * @return A result object with either a username or an error.
     */
    public static Result<Username> fromEditText(EditText object) {
        String inner = object.getText().toString();
        return Username.fromString(inner);
    }

}
