package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash3130.Core.FirebaseManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mockito;

public class SettingsEspressoTest {
    @Before
    public void setUp() {
        FirebaseManager mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        ActivityScenario<SettingsActivity> scenario = ActivityScenario.launch(SettingsActivity.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.resetInstance();
    }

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
