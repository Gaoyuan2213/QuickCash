package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.mockito.ArgumentMatchers.any;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.controller.FirebaseManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class PasswordResetFormEspressoTest {

    private FirebaseManager mockFirebaseManager;

    @Before
    public void setup() {
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        ActivityScenario<PasswordResetForm> scenario = ActivityScenario.launch(PasswordResetForm.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.resetInstance();
    }

    @Test
    public void validNewPasswordTest() {
        Espresso.onView(withId(R.id.editTextTextPassword)).perform(typeText("Password123!"));
        Espresso.onView(withId(R.id.editTextTextPassword3)).perform(typeText("Password123!"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.passwordConfirmButton)).perform(click());
    }

    @Test
    public void testClickSubmitButton() {
        Espresso.onView(withId(R.id.passwordConfirmButton)).perform(click());
    }
}
