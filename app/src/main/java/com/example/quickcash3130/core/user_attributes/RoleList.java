package com.example.quickcash3130.core.user_attributes;

import java.util.ArrayList;

public class RoleList {

    private ArrayList<Role> inner;

    public RoleList() {
        this(new ArrayList<>());
    }

    /**
     * Constructor for the [`RoleList`] object.
     * @param roles
     */
    public RoleList(ArrayList<Role> roles) {
        this.inner = roles;
    }

    /**
     * Adds a role to the role list. This method checks if the role already exists and returns false
     * if it does.
     * @param role The role being added.
     * @return A boolean representing if the value was added successfully.
     */
    public boolean insert(Role role) {
        if (this.inner.contains(role)) {
            return false;
        }
        else {
            this.inner.add(role);
            return true;
        }
    }

    /**
     * Constructs a new [`RoleList`] object from an individual role string.
     * This is being done without overloading to make function calls less annoying.
     * @param role This is a role object being constructed.
     * @return A [`RoleList`] object.
     */
    public static RoleList from_role(Role role) {
        ArrayList<Role> inner = new ArrayList<>();
        if (role != null) {
            inner.add(role);
        }
        return new RoleList(inner);
    }

    /**
     * Constructs a new [`RoleList`] object from a string.
     * @param role A string
     * @return A [`RoleList`] object.
     * @see RoleList#from_role(Role)
     */
    public static RoleList from_role_string(String role) {
        Role role_val = Role.from_string(role);
        return RoleList.from_role(role_val);
    }

}
