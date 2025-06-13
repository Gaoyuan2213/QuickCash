package com.example.quickcash3130.Core.UserAttributes;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;

import java.util.ArrayList;

public class RoleList {

    private final @NonNull ArrayList<Role> inner;

    public RoleList() {
        this(new ArrayList<>());
    }

    /**
     * Constructor for the [`RoleList`] object.
     * @param roles The roles that are used to construct this object.
     */
    public RoleList(@NonNull ArrayList<Role> roles) {
        this.inner = roles;
    }

    public @NonNull ArrayList<Role> getInner() {
        return this.inner;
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
    public static RoleList fromRole(Role role) {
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
     * @see RoleList#fromRole(Role)
     */
    public static Result<RoleList> fromRoleString(@NonNull String role) {
        Result<Role> maybe_role = Role.fromString(role);

        if (maybe_role.isError()) {
            return Result.err(maybe_role.getError());
        }

        return Result.ok(RoleList.fromRole(maybe_role.unwrap()));
    }

}