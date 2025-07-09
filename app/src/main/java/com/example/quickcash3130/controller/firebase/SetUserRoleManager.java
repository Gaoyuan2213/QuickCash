package com.example.quickcash3130.controller.firebase;

import com.example.quickcash3130.model.userattribute.Role;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * utility class manages backend functionality to set a user's role
 */
public final class SetUserRoleManager {

    // instance cannot be initialized, utility class
    private SetUserRoleManager() { }

    /**
     * interface defines the callback for the setUserRole() method below
     */
    public interface Callback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method sets the role of the user currently logged in to the given role
     * @param role the role to set the user to
     * @param callback the callback that is called when either the set succeeds or fails
     */
    public static void setUserRole(Role role, Callback callback) {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) {
            callback.reject(new Exception("User not logged in"));
            return;
        }
        DatabaseReference roleRef = FirebaseDatabase.getInstance()
                .getReference("users").child(userId).child("role");
        roleRef.setValue(role.toString());
        callback.resolve();
    }
}
