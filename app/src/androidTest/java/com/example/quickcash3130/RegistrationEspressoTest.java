package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash3130.Core.LocationData;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mockito;

public class RegistrationEspressoTest {

    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;

    @Before
    public void setup() {
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.doNothing().when(mockFirebaseManager).register(any(), any(), any(), any(), any());
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        mockLocationPermissionManager = Mockito.mock(LocationPermissionManager.class);
        Mockito.doAnswer(invocation -> {
            LocationPermissionManager.Listener listener = invocation.getArgument(0);
            listener.invoke(new LocationData(0.0, 0.0, "Test Ave"));
            return null;
        }).when(mockLocationPermissionManager).getLocation(any());
        LocationPermissionManager.setInstanceToMock(mockLocationPermissionManager);

        ActivityScenario<Registration> scenario = ActivityScenario.launch(Registration.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
    }

    @Test
    public void testInputsAreFunctioning() {
        Espresso.onView(withId(R.id.resetPasswordEmail)).perform(typeText("email@email.com"));
        Espresso.onView(withId(R.id.registrationUsernameInputField)).perform(typeText("username"));
        Espresso.onView(withId(R.id.registrationPasswordInputField)).perform(typeText("Password1!"));
        Espresso.onView(withId(R.id.registrationConfirmPasswordInputField)).perform(typeText("Password1!"));

        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.registrationSubmitBtn)).perform(click());
        Mockito.verify(mockFirebaseManager, times(1)).register(any(), any(), any(), any(), any());
    }
}