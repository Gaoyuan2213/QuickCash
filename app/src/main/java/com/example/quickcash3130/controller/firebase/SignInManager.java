package com.example.quickcash3130.controller.firebase;

import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Password;
import com.google.firebase.auth.FirebaseAuth;

/**
 * utility class manages backend logic for users to sign in to their accounts
 */
public final class SignInManager {

    // instance cannot be initialized, utility class
    private SignInManager() { }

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

                // check if the user metadata is stored correctly
                FirebaseManager.getInstance().getUser(new UserManager.Callback() {
                    @Override
                    public void resolve(UserData user) {
                        callback.resolve();
                    }

                    @Override
                    public void reject(Exception e) {
                        callback.reject(new Exception("Something went wrong, please use a different account: " + e.getMessage()));
                    }
                });
            });
    }
}