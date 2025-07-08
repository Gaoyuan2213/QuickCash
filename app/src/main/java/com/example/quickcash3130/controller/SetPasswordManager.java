package com.example.quickcash3130.controller;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.UserAttributes.Password;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * utility class manages backend functionality to set a user's password
 */
public final class SetPasswordManager {

    // instance cannot be initialized, utility class
    private SetPasswordManager() { }

    /**
     * interface defines the callback used in the setPassword() method below
     */
    public interface Callback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method sets the password of the user currently logged in to the new password
     * @param password the new password to change the user's password to
     * @param callback the callback that is called when the set either succeeds or fails
     */
    public static void setPassword(Password password, Callback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            callback.reject(new Exception("Not logged in"));
            return;
        }

        user.updatePassword(password.getInner()).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (!task.isSuccessful()) {
                    callback.reject(new Exception("Failed to update password"));
                    return;
                }

                callback.resolve();
            }
        });
    }
}
