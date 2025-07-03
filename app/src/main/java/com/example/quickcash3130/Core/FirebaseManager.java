package com.example.quickcash3130.Core;

import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Core.RustTypes.Result;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.example.quickcash3130.PasswordResetForm;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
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
     * interface defines the callback used in the register() method
     */
    public interface RegisterCallback {
        void resolve(User user); // when successful, will pass the new user to the callback
        void reject(Exception e); // when fail, will pass the exception to the callback
    }

    /**
     * method registers a new account with the given email and password, if valid
     * @param email the email of the user
     * @param password the password of the user
     * @param username the username of the user
     * @param callback the callback that is called after the registration either succeeds or fails
     */
    public void register(
        Email email,
        Password password,
        Username username,
        Role role,
        RegisterCallback callback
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
     * interface defines the callback used in the signIn() method
     */
    public interface SignInCallback {
        void resolve();
        void reject(Exception signInException);
    }

    /**
     * method signs the user into their account if the email and password are valid
     * @param email the email of the user
     * @param password the password of the user
     * @param callback the callback which is called after the sign in either succeeds or fails
     */
    public void signIn(Email email, Password password, SignInCallback callback) {
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email.getInner(), password.getInner())
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    callback.reject(task.getException());
                    return;
                }

                callback.resolve();
            });
    }


    /**
     * method signs the user out of their account
     */
    public void signOut() {
        FirebaseAuth.getInstance().signOut();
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
    private Result<User> createUserMetadata(String userId, Email email, Username username, Role role) {
        User newUser = new User(
                userId,
                username,
                email,
                RoleList.fromRole(role)
        );
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.child(userId).setValue(newUser);
        return Result.ok(newUser);
    }


    /**
     * method checks if the user is logged in to an account
     * @return true if the user is logged in
     */
    public boolean isLoggedIn() {
        return FirebaseAuth.getInstance().getUid() != null;
    }


    /**
     * method gets the email of the user currently logged in
     * @return the email of the user, as a string
     */
    public String getUserEmail() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { return null; }
        return user.getEmail();
    }


    /**
     * interface defines the callback used in the getUser() method below
     */
    public interface UserCallback {
        void resolve(User user);
        void reject(Exception e);
    }

    /**
     * Gets specified user and executes passed callback on the data.
     * @param callback The callback which is the function that will run on the supplied user data.
     */
    public void getUser(UserCallback callback) {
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
                ArrayList<String> roles = snapshot.child("roles")
                        .getValue(new GenericTypeIndicator<>() { });

                String role = (roles == null || roles.isEmpty()) ? null : roles.get(0);

                Result<Email> maybeEmail = Email.fromString(emailString);
                Result<Username> maybeUsername = Username.fromString(usernameString);
                Result<RoleList> maybeRoleList = RoleList.fromRoleString(role);

                if (maybeEmail.isError()) {
                    callback.reject(maybeEmail.getError());
                    return;
                }
                if (maybeUsername.isError()) {
                    callback.reject(maybeUsername.getError());
                    return;
                }
                else if (maybeRoleList.isError()) {
                    callback.reject(maybeRoleList.getError());
                    return;
                }

                User newUser = new User(
                    uid,
                    maybeUsername.unwrap(),
                    maybeEmail.unwrap(),
                    maybeRoleList.unwrap()
                );

                callback.resolve(newUser);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Cancelled DB execution! Error: " + error);
                callback.reject(new RuntimeException("Failed to get user"));
            }
        });
    }


    /**
     * interface defines the callback for the setUserRole() method below
     */
    public interface SetUserRoleCallback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method sets the role of the user currently logged in to the given role
     * @param role the role to set the user to
     */
    public void setUserRole(Role role, SetUserRoleCallback callback) {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) {
            callback.reject(new Exception("User not logged in"));
            return;
        }
        DatabaseReference roleRef = FirebaseDatabase.getInstance()
            .getReference("users").child(userId).child("roles").child("0");
        roleRef.setValue(role.toString());
        callback.resolve();
    }


    /**
     * interface defines the callback used in the setPassword() method below
     */
    public interface SetPasswordCallback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * method sets the password of the user currently logged in to the new password
     * @param password the new password to change the user's password to
     */
    public void setPassword(Password password, SetPasswordCallback callback) {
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
