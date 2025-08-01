package com.example.quickcash3130.controller.firebase;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;

import java.util.ArrayList;
import java.util.List;

/**
 * utility class defines methods to get and update favourite jobs
 */
public final class FavouriteJobsManager {

    private static final String USERS_REFERENCE_NAME = "users";
    private static final String FAVOURITES_REFERENCE_NAME = "favourites";

    private FavouriteJobsManager() { }

    /**
     * Interface for getting favourited jobs
     */
    public interface GetCallback {
        void resolve(List<String> favourites);
        void reject(Exception e);
    }

    /**
     * Interface for adding/removing favourites
     */
    public interface SetCallback {
        void resolve();
        void reject(Exception e);
    }

    /**
     * Get the list of favourited job IDs for the current employee
     */
    public static void getEmployeeFavouritedJobs(GetCallback callback) {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() != Role.EMPLOYEE) {
                    callback.reject(new Exception("Must be employee"));
                    return;
                }

                DatabaseReference userRef = FirebaseDatabase.getInstance()
                        .getReference(USERS_REFERENCE_NAME)
                        .child(user.getId())
                        .child(FAVOURITES_REFERENCE_NAME);

                userRef.get().addOnSuccessListener(snapshot -> {
                    List<String> favourites = new ArrayList<>();
                    for (DataSnapshot favSnap : snapshot.getChildren()) {
                        String jobId = favSnap.getValue(String.class);
                        if (jobId != null) {
                            favourites.add(jobId);
                        }
                    }
                    callback.resolve(favourites);
                }).addOnFailureListener(callback::reject);
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });
    }

    public static void addFavourite(String jobId, SetCallback callback) {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                addFavourite(user.getId(), jobId, callback);
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });
    }

    public static void removeFavourite(String jobId, SetCallback callback) {
        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                removeFavourite(user.getId(), jobId, callback);
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });
    }


    /**
     * Add a job to the user's favourites list
     */
    public static void addFavourite(String userId, String jobId, SetCallback callback) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference(USERS_REFERENCE_NAME)
                .child(userId)
                .child(FAVOURITES_REFERENCE_NAME);

        ref.get().addOnSuccessListener(snapshot -> {
            List<String> favs = new ArrayList<>();
            for (DataSnapshot snap : snapshot.getChildren()) {
                String val = snap.getValue(String.class);
                if (val != null && !val.equals(jobId)) {
                    favs.add(val);
                }
            }
            favs.add(jobId);
            ref.setValue(favs)
                    .addOnSuccessListener(unused -> callback.resolve())
                    .addOnFailureListener(callback::reject);
        }).addOnFailureListener(callback::reject);
    }

    /**
     * Remove a job from the user's favourites list
     */
    public static void removeFavourite(String userId, String jobId, SetCallback callback) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference(USERS_REFERENCE_NAME)
                .child(userId)
                .child(FAVOURITES_REFERENCE_NAME);

        ref.get().addOnSuccessListener(snapshot -> {
            List<String> favs = new ArrayList<>();
            for (DataSnapshot snap : snapshot.getChildren()) {
                String val = snap.getValue(String.class);
                if (val != null && !val.equals(jobId)) {
                    favs.add(val);
                }
            }
            ref.setValue(favs)
                    .addOnSuccessListener(unused -> callback.resolve())
                    .addOnFailureListener(callback::reject);
        }).addOnFailureListener(callback::reject);
    }
}
