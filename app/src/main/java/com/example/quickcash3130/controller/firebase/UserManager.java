package com.example.quickcash3130.controller.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash3130.util.rusttype.Result;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * utility class manages backend logic to get user information from the database
 */
public final class UserManager {

    // instance cannot be initialized, utility class
    private UserManager() { }

    /**
     * interface defines the callback used in the getUser() method below
     */
    public interface Callback {
        void resolve(UserData user);
        void reject(Exception e);
    }

    /**
     * Gets specified user and executes passed callback on the data.
     * @param callback The callback which is the function that will run on the supplied user data.
     */
    public static void getUser(Callback callback) {
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            callback.reject(new RuntimeException("Not logged in"));
            return;
        }

        DatabaseReference dbref = db
                .getReference("users")
                .child(uid);

        dbref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String uid = snapshot.child("id").getValue(String.class);
                String emailString = snapshot.child("email").getValue(String.class);
                String usernameString = snapshot.child("username").getValue(String.class);
                String role = snapshot.child("role").getValue(String.class);

                Result<Email> maybeEmail = Email.fromString(emailString);
                Result<Username> maybeUsername = Username.fromString(usernameString);
                Result<Role> maybeRole = Role.fromString(role);

                if (maybeEmail.isError()) {
                    callback.reject(maybeEmail.getError());
                    FirebaseManager.getInstance().signOut(); // sign out if there is an error
                    return;
                }
                if (maybeUsername.isError()) {
                    callback.reject(maybeUsername.getError());
                    FirebaseManager.getInstance().signOut(); // sign out if there is an error
                    return;
                }
                else if (maybeRole.isError()) {
                    callback.reject(maybeRole.getError());
                    FirebaseManager.getInstance().signOut(); // sign out if there is an error
                    return;
                }

                UserData newUser = new UserData(
                        uid,
                        maybeUsername.unwrap(),
                        maybeEmail.unwrap(),
                        maybeRole.unwrap()
                );

                callback.resolve(newUser);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Cancelled DB execution! Error: " + error);
                callback.reject(new RuntimeException("Failed to get user"));
                FirebaseManager.getInstance().signOut(); // sign out if there is an error
            }
        });
    }
}
