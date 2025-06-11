package com.example.quickcash3130.core.user_attributes;

import android.view.View;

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
    public static Role from_string(String role) {
        if (role.equals(Role.EMPLOYER.to_string())) {
            return Role.EMPLOYER;
        }
        else if (role.equals(Role.EMPLOYEE.to_string())) {
            return Role.EMPLOYEE;
        }
        else {
            return null;
        }
    }

    /**
     * Constructs a string from the enum instance.
     * This is used to check against variants in [`Role::from_string`].
     * This method should be used to serialize the role for things such as database storage.
     * @return A string which contents were derived from the role.
     */
    public String to_string() {
        return String.valueOf(this);
    }

    /**
     * Constructs a welcome message based on role.
     * This was initially built such that the dashboard can have a nice way of greeting users.
     * @return A welcome message string, dependent on the role.
     */
    public String get_welcome_message() {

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