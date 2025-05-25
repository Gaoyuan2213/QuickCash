package com.example.quickcash3130;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String id;
    private String username;
    private String email;
    private List<String> roles;

    public User() { // Required to work with Firebase
        roles = new ArrayList<String>();
    }

    public User(String id, String username, String email, String role){
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = new ArrayList<String>();;
        this.roles.add(role);
    }

    public User(String id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = new ArrayList<String>();
        this.roles.add(String.valueOf(Roles.EMPLOYEE));
    }

    // Getters
    public String getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getEmail() {
        return this.email;
    }

    public List<String> getRoles() {
        return this.roles;
    }

    // Setters
    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void addRoles(String role) {
        if (!this.roles.contains(role)) {
            this.roles.add(role);
        }
    }

    public void removeRole(String role) {
        this.roles.remove(role);
    }
}
