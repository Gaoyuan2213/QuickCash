package com.example.quickcash3130;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseManager {

    FirebaseDatabase db;
    FirebaseAuth fAuth;

    public FirebaseManager() {
        db = FirebaseDatabase.getInstance();
        fAuth = FirebaseAuth.getInstance();
    }

    public void signOut() {
        fAuth.signOut();
    }
}
