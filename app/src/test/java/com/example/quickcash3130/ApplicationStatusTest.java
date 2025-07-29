package com.example.quickcash3130;

import static org.junit.Assert.assertEquals;

import com.example.quickcash3130.model.ApplicationStatus;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class ApplicationStatusTest {

    /**
     * This test ensures that the ApplicationStatus object can be serialized and looks like a string for backwards compatibility reasons.
     */
    @Test
    public void testSerialization() {

        assertEquals("Serialized value doesn't match expected!", "ACCEPTED", ApplicationStatus.ACCEPTED.name());
        assertEquals("Serialized value doesn't match expected!", "DECLINED", ApplicationStatus.DECLINED.name());
        assertEquals("Serialized value doesn't match expected!", "PENDING", ApplicationStatus.PENDING.name());

    }

}