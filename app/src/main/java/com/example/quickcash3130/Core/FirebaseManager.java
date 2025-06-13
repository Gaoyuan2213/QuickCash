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
import java.util.function.Function;

public class FirebaseManager {

    FirebaseDatabase db;
    FirebaseAuth fAuth;

    public FirebaseManager() {
        db = FirebaseDatabase.getInstance("https://quick-cash-3130-default-rtdb.firebaseio.com/");
        fAuth = FirebaseAuth.getInstance();
    }

    /**
     * Gets specified user and executes passed callback on the data.
     * @param uid The ID of the user being requested.
     * @param callback The callback which is the funciton that will run on the supplied user data.
     */
    public void getUser(String uid, Function<Result<User>, Void> callback) {

        DatabaseReference dbref = this.db
            .getReference("users")
            .child(uid)
            ;

        dbref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                String uid = snapshot.child("id").getValue(String.class);
                String email_string = snapshot.child("email").getValue(String.class);
                String username_string = snapshot.child("username").getValue(String.class);
                ArrayList<String> roles = snapshot.child("roles")
                        .getValue(new GenericTypeIndicator<ArrayList<String>>() { });

                String role;
                if (roles == null || roles.isEmpty()) {
                    role = null;
                }
                else {
                    role = roles.get(0);
                }

                Result<Email> maybe_email = Email.fromString(email_string);
                Result<Username> maybe_username = Username.fromString(username_string);
                Result<RoleList> maybe_role_list = RoleList.fromRoleString(role);

                Result<User> userResult = null;

                if (maybe_email.isError()) {
                    userResult = Result.err(maybe_email.getError());
                }
                else if (maybe_username.isError()) {
                    userResult = Result.err(maybe_username.getError());
                }
                else if (maybe_role_list.isError()) {
                    userResult = Result.err(maybe_role_list.getError());
                }

                if (userResult == null) {
                    User new_user = new User(uid, maybe_username.unwrap(),
                            maybe_email.unwrap(),
                            maybe_role_list.unwrap()
                    );
                    userResult = Result.ok(new_user);
                }

                callback.apply(userResult); // calls the callback.

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Cancelled DB execution! Error: " + error);
            }
        });

    }

    public void signOut() {
        fAuth.signOut();
    }
}
