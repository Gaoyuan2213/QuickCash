package com.example.quickcash3130;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withSubstring;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.PostJobActivity;

import org.junit.Test;

/**
 * test class tests the contents of the post job form pages
 */
public class PostJobEspressoTest extends EspressoTestInitializer<PostJobActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYER);
    }

    @Override
    protected ActivityScenario<PostJobActivity> getScenario() {
        return ActivityScenario.launch(PostJobActivity.class);
    }

    /**
     * test checks if the 'Add my location' button correctly adds the location
     */
    @Test
    public void postJobAddLocationTest() {
        onView(withSubstring("Add my location"))
                .perform(click());

        onView(withSubstring(FAKE_LOCATION.getName()))
                .check(matches(isDisplayed()));
    }
}
