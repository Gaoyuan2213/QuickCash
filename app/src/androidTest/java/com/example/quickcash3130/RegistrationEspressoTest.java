package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.view.Registration;

import org.junit.Test;
import org.mockito.Mockito;

public class RegistrationEspressoTest extends EspressoTestInitializer<Registration> {

    @Override
    protected void defineMocks() {
        defineLoggedOut();
    }

    @Override
    protected ActivityScenario<Registration> getScenario() {
        return ActivityScenario.launch(Registration.class);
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