package com.example.quickcash3130.Core;

import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.example.quickcash3130.DashboardActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class User {

    public @NonNull String id;
    public @NonNull Username username;
    public @NonNull Email email;
    public @NonNull RoleList roles;

    /**
     * Constructor for the User Class.
     * This is the main constructor that should be used for all method
     * over-riding functions.
     * @param id        The ID of the user
     * @param username  The users username
     * @param email     The email of the user
     * @param roles     The roles the user is associated with.
     */
    public User(@NonNull String id, @NonNull Username username, @NonNull Email email, @NonNull RoleList roles) {

        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }

    public User() { // Required to work with Firebase
        // wOw jAvA
        this((String) null, (Username) null, (Email) null, (RoleList) null);
    }

    public User(@NonNull String id, @NonNull Username username, @NonNull Email email) {
        this(id, username, email, new RoleList());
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
    public void setUsername(@NonNull Username username) {
        this.username = username;
    }

    public void setEmail(@NonNull Email email) {
        this.email = email;
    }

    public void setRoles(@NonNull RoleList roles) {
        this.roles = roles;
    }

}