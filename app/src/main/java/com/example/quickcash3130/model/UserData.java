package com.example.quickcash3130.model;

import androidx.annotation.NonNull;

import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.google.firebase.database.IgnoreExtraProperties;

import java.io.IOException;
import java.io.Serializable;

@IgnoreExtraProperties
public class UserData implements Serializable {

    private final @NonNull String id;
    private final @NonNull Username username;
    private final @NonNull Email email;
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
    public UserData(
        @NonNull String id,
        @NonNull Username username,
        @NonNull Email email,
        @NonNull Role role
    ) {

        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    // Required to work with Firebase
    public UserData() {
        this(null, null, null, null);
    }

    // Getters
    public @NonNull String getId() {
        return this.id;
    }

    public @NonNull String getUsername() {
        return this.username.toString();
    }

    public @NonNull String getEmail() {
        return this.email.toString();
    }

    public @NonNull Role getRole() {
        return this.role;
    }

    // Setters
    public void setRole(@NonNull Role role) {
        this.role = role;
    }


    // methods implement default serialization behavior
    private void readObject(java.io.ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }

    private void writeObject(java.io.ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
    }
}