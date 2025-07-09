package com.example.quickcash3130.model.userattribute;

import androidx.annotation.NonNull;

public class ID {

    private final @NonNull String inner;

    public ID() {
        this.inner = "";
    }

    public ID(@NonNull String id) {
        this.inner = id;
    }

    public @NonNull String getId() {
        return this.inner;
    }

    public @NonNull String getInner() {
        return this.inner;
    }

}