package com.example.quickcash3130.Core.UserAttributes;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;

public enum Role {

    /**
     * The employer role.
     */
    EMPLOYER,
    /**
     * The employee role.
     */
    EMPLOYEE;

    /**
     * Constructs a `Role` from a string.
     * @param role The String representation of the role
     * @return     Either an enum instance of the role or null (if invalid).
     */
    public static Result<Role> fromString(String role) {
        if (role == null) {
            return Result.err(new RuntimeException("Role not given"));
        }
        if (role.equals(Role.EMPLOYER.toString())) {
            return Result.ok(Role.EMPLOYER);
        }
        if (role.equals(Role.EMPLOYEE.toString())) {
            return Result.ok(Role.EMPLOYEE);
        }
        else {
            return Result.err(new RuntimeException("Failed to get role from string: " + role));
        }
    }

    // /**
    //  * Constructs a string from the enum instance.
    //  * This is used to check against variants in [`Role::from_string`].
    //  * This method should be used to serialize the role for things such as database storage.
    //  * @return A string which contents were derived from the role.
    //  */
    // @Override
    // public @NonNull String toString() {
    //     return String.valueOf(this);
    // }

    public @NonNull String getRole() {
        return this.toString();
    }

    /**
     * Constructs a welcome message based on role.
     * This was initially built such that the dashboard can have a nice way of greeting users.
     * @return A welcome message string, dependent on the role.
     */
    public @NonNull String getWelcomeMessage() {

        if (this == Role.EMPLOYEE) {
            return "Welcome, Employer!";
        }
        else if (this == Role.EMPLOYER) {
            return "Welcome, Employee!";
        }
        else {
            throw new RuntimeException("Role NOT FOUND!");
        }
    }

}