package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.controller.FirebaseManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;


public class ResetPasswordEspressoTest {
    @Before
    public void setup() {
        FirebaseManager mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        ActivityScenario<ResetPassword> scenario = ActivityScenario.launch(ResetPassword.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.resetInstance();
    }

    @Test
    public void checkValidEmailTest() {
        Espresso.onView(withId(R.id.resetPasswordEmail)).perform(typeText("garfieldthecat@email.com"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.registrationSubmitBtn)).perform(click());
    }
}