package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;


public class ResetPasswordEspressoTest {
    @Rule
    public ActivityScenarioRule<ResetPassword> settingsActivityScenarioRule =
            new ActivityScenarioRule<>(ResetPassword.class);

    @Test
    public void checkValidEmailTest() {
        Espresso.onView(withId(R.id.resetPasswordEmail)).perform(typeText("garfieldthecat@email.com"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.EmailSubmitBtn)).perform(click());
    }

    @Test
    public void validNewPasswordTest() {
        Espresso.onView(withId(R.id.editTextTextPassword)).perform(typeText("Password123"));
        Espresso.onView(withId(R.id.editTextTextPassword3)).perform(typeText("Password123"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.passwordConfirmButton)).perform(click());
    }

    @After
    public void tearDown() throws Exception {
    }
}
