package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;

import android.content.Context;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.concurrent.ExecutionException;

public class RegistrationEspressoTest {

    @Rule
    public ActivityScenarioRule<Registration> settingsActivityScenarioRule =
            new ActivityScenarioRule<>(Registration.class);


    @Before
    public void setUp() throws Exception {
    }

    @Test
    public void testInputsAreFunctioning() {

        Espresso.onView(withId(R.id.registrationEmailInput)).perform(typeText("email@email.com"));
        Espresso.onView(withId(R.id.registrationUsernameInputField)).perform(typeText("username"));
        Espresso.onView(withId(R.id.registrationPasswordInputField)).perform(typeText("password1"));
        Espresso.onView(withId(R.id.registrationConfirmPasswordInputField)).perform(typeText("password1"));

        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.registrationSubmitBtn)).perform(click());

    }

    @After
    public void tearDown() throws Exception {
    }

}