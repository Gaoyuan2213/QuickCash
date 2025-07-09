package com.example.quickcash3130.model.userattribute;

import androidx.annotation.NonNull;

/**
 * This class represents an ID from firebase.
 */
public class ID {

    private final @NonNull String inner;

    public ID() {
        this.inner = "";
    }

    /**
     * Constructor for creating an ID.
     * @param id  The ID to construct the object out of.
     */
    public ID(@NonNull String id) {
        this.inner = id;
    }

    /**
     * Gets the ID as a string.
     */
    public @NonNull String getId() {
        return this.inner;
    }

    /**
     * Returns the inner value.
     */
    public @NonNull String getInner() {
        return this.inner;
    }

}
