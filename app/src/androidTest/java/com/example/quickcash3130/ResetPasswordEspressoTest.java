package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.mockito.ArgumentMatchers.any;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.view.ResetPassword;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;


public class ResetPasswordEspressoTest {

    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;

    @Before
    public void setup() {
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        mockLocationPermissionManager = Mockito.mock(LocationPermissionManager.class);
        Mockito.doAnswer(invocation -> {
            LocationPermissionManager.Listener listener = invocation.getArgument(0);
            listener.invoke(new LocationData(0.0, 0.0, "Test Ave"));
            return null;
        }).when(mockLocationPermissionManager).getLocation(any());
        LocationPermissionManager.setInstanceToMock(mockLocationPermissionManager);

        ActivityScenario<ResetPassword> scenario = ActivityScenario.launch(ResetPassword.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
    }

    @Test
    public void checkValidEmailTest() {
        Espresso.onView(withId(R.id.resetPasswordEmail)).perform(typeText("garfieldthecat@email.com"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.registrationSubmitBtn)).perform(click());
    }
}