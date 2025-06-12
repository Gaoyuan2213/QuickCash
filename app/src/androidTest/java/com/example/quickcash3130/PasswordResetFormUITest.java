package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;

public class PasswordResetFormUITest {
    @Rule
    public ActivityScenarioRule<PasswordResetForm> settingsActivityScenarioRule = new ActivityScenarioRule<>(PasswordResetForm.class);

    @Test
    public void testEnterPasswords() {
        Espresso.onView(withId(R.id.editTextTextPassword)).perform(typeText("MyNewPassword1"));
        Espresso.onView(withId(R.id.editTextTextPassword3)).perform(typeText("MyNewPassword1"));
    }

    @Test
    public void testClickSubmitButton() {
        Espresso.onView(withId(R.id.passwordConfirmButton)).perform(click());
    }


}
