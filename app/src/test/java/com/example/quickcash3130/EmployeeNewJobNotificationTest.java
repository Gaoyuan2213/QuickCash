package com.example.quickcash3130;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.quickcash3130.controller.notification.AppNotificationManager;
import com.example.quickcash3130.initializer.ApplicationTestInitializer;
import com.example.quickcash3130.model.LocationData;

import org.junit.Test;

public class EmployeeNewJobNotificationTest extends ApplicationTestInitializer {
    @Override
    protected void defineMocks() { /* no extra mock initiation necessary */ }

    @Test
    public void employeeNewJobNotificationReceiveWhenNearbyTest() {
        LocationData nearbyJobLocation =
            new LocationData(44.650, -63.619, "Halifax Shopping Centre");

        assertTrue(
            "Job should be considered nearby",
            AppNotificationManager.getInstance(null).isNearby(null, nearbyJobLocation)
        );
    }

    @Test
    public void employeeNewJobNotificationDontReceiveWhenFarTest() {
        LocationData nearbyJobLocation =
            new LocationData(46.233, -63.147, "Charlottetown");

        assertFalse(
            "Job should not be considered nearby",
            AppNotificationManager.getInstance(null).isNearby(null, nearbyJobLocation)
        );
    }
}
