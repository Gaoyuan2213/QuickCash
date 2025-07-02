package com.example.quickcash3130.Core;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

/**
 * class is a singleton-based class that encapsulates Firebase logic,
 *    and works with mocking so that tests can bypass access to the Firebase
 */
public class FirebaseManager {

    private static FirebaseManager instance; // the instance of the singleton

    private FirebaseManager() {
        // private constructor
    }

    /**
     * method gets the instance of the singleton, instantiating it if it does not yet exist
     * @return the instance of the singleton
     */
    public static FirebaseManager getInstance() {
        if (instance == null) {
            resetInstance();
        }
        return instance;
    }

    /**
     * method changes the instance from a valid instance to a mocked fake,
     *    used in testing to avoid needing to directly access the Firebase
     * @param mock the mock to set as the new instance
     */
    public static void setInstanceToMock(FirebaseManager mock) {
        instance = mock;
    }

    /**
     * method resets the instance to a valid instance
     */
    public static void resetInstance() {
        instance = new FirebaseManager();
    }

    /**
     * method checks if the user is logged in to an account
     * @return true if the user is logged in
     */
    public boolean isLoggedIn() {
        return FirebaseAuth.getInstance().getUid() != null;
    }

    /**
     * method signs the user out of their account
     */
    public void signOut() {
        FirebaseAuth.getInstance().signOut();
    }


    /**
     * interface defines the callback used in the getUser() method below
     */
    public interface UserCallback {
        void invoke(Result<User> userResult);
    }

    /**
     * Gets specified user and executes passed callback on the data.
     * @param callback The callback which is the function that will run on the supplied user data.
     */
    public void getUser(UserCallback callback) {
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            callback.invoke(Result.err(new RuntimeException("Not logged in")));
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
                ArrayList<String> roles = snapshot.child("roles")
                        .getValue(new GenericTypeIndicator<>() { });

                String role = (roles == null || roles.isEmpty()) ? null : roles.get(0);

                Result<Email> maybeEmail = Email.fromString(emailString);
                Result<Username> maybeUsername = Username.fromString(usernameString);
                Result<RoleList> maybeRoleList = RoleList.fromRoleString(role);

                Result<User> userResult = null;

                if (maybeEmail.isError()) {
                    userResult = Result.err(maybeEmail.getError());
                }
                else if (maybeUsername.isError()) {
                    userResult = Result.err(maybeUsername.getError());
                }
                else if (maybeRoleList.isError()) {
                    userResult = Result.err(maybeRoleList.getError());
                }

                if (userResult == null) {
                    User newUser = new User(uid, maybeUsername.unwrap(),
                            maybeEmail.unwrap(),
                            maybeRoleList.unwrap()
                    );
                    userResult = Result.ok(newUser);
                }

                callback.invoke(userResult);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Cancelled DB execution! Error: " + error);
                callback.invoke(Result.err(new RuntimeException("Failed to get user")));
            }
        });
    }
}
