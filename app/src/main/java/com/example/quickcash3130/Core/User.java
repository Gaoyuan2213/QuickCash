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

    // public Result<User> fromFirebase(FirebaseDatabase firebase, String uid) {
    //     DatabaseReference dbref = firebase.getReference("users").child(uid);

    //     Result<User> response;

    //     dbref.addListenerForSingleValueEvent(new ValueEventListener() {
    //         @Override
    //         public void onDataChange(DataSnapshot snapshot) {
    //             if (snapshot.exists()) {

    //                 String id_string = snapshot.child("id").getValue(String.class);
    //                 String username_string = snapshot.child("username").getValue(String.class);
    //                 String email_string = snapshot.child("email").getValue(String.class);
    //                 List<String> role_list_string = snapshot.child("roles").getValue(ArrayList.class>);

    //                 Result<Username> maybe_username = Username.fromString(username_string);
    //                 Result<Email> maybe_email = Email.fromString(email_string);
    //                 RoleList role_list = RoleList.fromRoleString(role_list_string.get(0));

    //                 if (maybe_username.isError()) {
    //                     response = Result.err(maybe_username.getError());
    //                     return;
    //                 }
    //                 if (maybe_email.isError()) {
    //                     response = Result.err(maybe_email.getError());
    //                     return;
    //                 }


    //                 User new_user = new User(id_string,
    //                         maybe_username.getOrElse("NOT_FOUND"),
    //                         maybe_email.getOrElse("NOT_FOUND"),
    //                         role_list);

    //                 response = Result.ok(new_user);
    //                 return;

    //             } else {
    //                 response = Result.err(new RuntimeException("Failed to get DB reference!"));
    //                 return;
    //             }
    //         }

    //     });

    //     return response;

    // }

}