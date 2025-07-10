package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.view.MainActivity;

import org.junit.Test;
import org.mockito.Mockito;


/**
 * test class tests if the login page correctly logs the user in
 */
public class LoginEspressoTest extends EspressoTestInitializer<MainActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedOut();
    }

    @Override
    protected ActivityScenario<MainActivity> getScenario() {
        return ActivityScenario.launch(MainActivity.class);
    }


    /**
     * test checks if clicking the login button with correct information initiates logging in on Firebase
     */
    @Test
    public void loginTest() {
        Espresso.onView(withId(R.id.emailInputField)).perform(typeText("email@email.com"));
        Espresso.onView(withId(R.id.passwordInputField)).perform(typeText("Password1!"));

        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.loginBtn)).perform(click());
        // make sure that clicking the login button calls the Firebase manager to sign in
        Mockito.verify(mockFirebaseManager, times(1)).signIn(any(), any(), any());
    }
}