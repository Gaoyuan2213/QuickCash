package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Rule;
import org.junit.Test;

public class SettingsEspressoTest {
    @Rule
    public ActivityScenarioRule<SettingsActivity> settingsActivityScenarioRule =
        new ActivityScenarioRule<>(SettingsActivity.class);

    @Test
    public void logoutConfirmationTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.logoutBtn)).perform(click());
        Espresso.onView(withId(R.id.logoutConfirmationPopup))
            .check(matches(isDisplayed()));
    }

    @Test
    public void resetPasswordTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.resetPasswordBtn)).perform(click());
    }
}
