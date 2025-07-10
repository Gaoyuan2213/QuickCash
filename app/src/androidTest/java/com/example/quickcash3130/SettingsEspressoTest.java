package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.SettingsActivity;

import org.junit.Test;


/**
 * test class tests the contents of the settings page
 */
public class SettingsEspressoTest extends EspressoTestInitializer<SettingsActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
    }

    @Override
    protected ActivityScenario<SettingsActivity> getScenario() {
        return ActivityScenario.launch(SettingsActivity.class);
    }


    /**
     * test checks if clicking on the log out button correctly displays a confirmation popup
     */
    @Test
    public void logoutConfirmationTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.logoutBtn)).perform(click());
        Espresso.onView(withId(R.id.logoutConfirmationPopup))
            .check(matches(isDisplayed()));
    }

    /**
     * test checks if the reset password button is correctly interactable
     */
    @Test
    public void resetPasswordTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.resetPasswordBtn)).perform(click());
    }
}
