package com.example.quickcash3130.controller;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * utility class manages backend logic to handle registering a new user account into the database
 */
public final class RegisterManager {

    // instance cannot be initialized, utility class
    private RegisterManager() { }

    /**
     * interface defines the callback used in the register() method
     */
    public interface Callback {
        void resolve(User user); // when successful, will run
        void reject(Exception e); // when fail, will pass the exception to the callback
    }


    /**
     * method registers a new account with the given email and password, if valid
     * @param email the email of the user
     * @param password the password of the user
     * @param username the username of the user
     * @param callback the callback that is called after the registration either succeeds or fails
     */
    public static void register(
            Email email,
            Password password,
            Username username,
            Role role,
            Callback callback
    ) {

        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email.getInner(), password.getInner())
            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {

                    // If we cannot connect, reject
                    if (!task.isSuccessful()) {
                        Exception e = task.getException();

                        String message = (e instanceof FirebaseAuthUserCollisionException)
                                ? "Email already registered."
                                : "Something went wrong";
                        callback.reject(new Exception(message));
                        return;
                    }

                    String userId = FirebaseAuth.getInstance().getUid();
                    if (userId == null) {
                        callback.reject(new Exception("Something went wrong."));
                        return;

                    }

                    // If we can create the user in remote database.
                    Result<User> maybeUser = createUserMetadata(userId, email, username, role);
                    if (maybeUser.isError()) {
                        callback.reject(maybeUser.getError());
                        return;
                    }

                    // Here we have a user in the database.
                    callback.resolve(maybeUser.unwrap());
                }
            });
    }


    /**
     * Constructs user metadata from fields.
     * Crashes the program if this gets called and one of the values isn't set properly.
     * @param userId The ID of the user whose metadata is being constructed.
     * @param email the email of the user
     * @param username the username of the user
     * @param role the role of the user
     * @return Result that holds the newly created User or an exception if failed
     */
    private static Result<User> createUserMetadata(String userId, Email email, Username username, Role role) {
        User newUser = new User(
                userId,
                username,
                email,
                role
        );
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.child(userId).setValue(newUser);
        return Result.ok(newUser);
    }
}
