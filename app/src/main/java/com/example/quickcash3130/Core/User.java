package com.example.quickcash3130.Core;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.Username;

public class User {

    private @NonNull String id;
    private @NonNull Username username;
    private @NonNull Email email;
    private @NonNull Role role;

    /**
     * Constructor for the User Class.
     * This is the main constructor that should be used for all method
     * over-riding functions.
     * @param id        The ID of the user
     * @param username  The users username
     * @param email     The email of the user
     * @param role     The role the user is associated with.
     */
    public User(String id, Username username, Email email, Role role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    public User() { // Required to work with Firebase
        // wOw jAvA
        this((String) null, (Username) null, (Email) null, (Role) null);
    }

    // Getters
    public String getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username.toString();
    }

    public String getEmail() {
        return this.email.toString();
    }

    public Role getRole() {
        return this.role;
    }

    // Setters
    public void setUsername(Username username) {
        this.username = username;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}