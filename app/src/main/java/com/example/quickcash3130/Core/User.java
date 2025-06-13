package com.example.quickcash3130.Core;

import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.example.quickcash3130.Core.UserAttributes.Username;

import java.util.List;

public class User {

    public String id;
    public Username username;
    public Email email;
    public RoleList roles;

    /**
     * Constructor for the User Class.
     * This is the main constructor that should be used for all method
     * over-riding functions.
     * @param id        The ID of the user
     * @param username  The users username
     * @param email     The email of the user
     * @param roles     The roles the user is associated with.
     */
    public User(String id, Username username, Email email, RoleList roles) {

        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }

    public User() { // Required to work with Firebase
        // wOw jAvA
        this((String) null, (Username) null, (Email) null, (RoleList) null);
    }

    public User(String id, Username username, Email email) {
        this(id, username, email, (RoleList) null);
    }

    // Getters
    public String getUsername() {
        return this.username.toString();
    }

    public String getEmail() {
        return this.email.toString();
    }

    public List<Role> getRoles() {
        return this.roles.getInner();
    }

    // Setters
    public void setUsername(Username username) {
        this.username = username;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public void setRoles(RoleList roles) {
        this.roles = roles;
    }

}