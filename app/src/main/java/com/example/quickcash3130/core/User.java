package com.example.quickcash3130.core;

import com.example.quickcash3130.core.user_attributes.Email;
import com.example.quickcash3130.core.user_attributes.ID;
import com.example.quickcash3130.core.user_attributes.Role;
import com.example.quickcash3130.core.user_attributes.RoleList;
import com.example.quickcash3130.core.user_attributes.Username;

import java.util.ArrayList;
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

}
