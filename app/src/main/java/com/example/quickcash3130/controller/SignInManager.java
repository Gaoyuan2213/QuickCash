package com.example.quickcash3130.controller;

import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.google.firebase.auth.FirebaseAuth;

/**
 * class manages backend logic for users to sign in to their accounts
 */
public class SignInManager {
    /**
     * interface defines the callback used in the signIn() method
     */
    public interface Callback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method signs the user into their account if the email and password are valid
     * @param email the email of the user
     * @param password the password of the user
     * @param callback the callback which is called after the sign in either succeeds or fails
     */
    public static void signIn(Email email, Password password, Callback callback) {
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email.getInner(), password.getInner())
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    callback.reject(task.getException());
                    return;
                }

                callback.resolve();
            });
    }
}