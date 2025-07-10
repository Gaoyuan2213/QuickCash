package com.example.quickcash3130.model.userattribute;

import com.example.quickcash3130.util.rusttype.Result;

/**
 * This enum represents the possible roles a user could have.
 */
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
}
