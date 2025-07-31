package com.example.quickcash3130.model;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
  * This enum represents the possible statuses of an application.
  */
public enum ApplicationStatus implements Serializable {

    ACCEPTED,
    DECLINED,
    PENDING,
    PAID,
    COMPLETED,
    ;

    /**
     * Constructs a `ApplicationStatus` from a string.
     * @param status The String representation of the status
     * @return       Either an enum instance of the status or null (if invalid).
     */
    public static ApplicationStatus fromString(@NonNull String status) throws IllegalArgumentException {

        for (ApplicationStatus s: values()) {
            if (s.toString().equals(status)) {
                return s;
            }
        }

        throw new IllegalArgumentException("Unknown status: " + status);

    }

}