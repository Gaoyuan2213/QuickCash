package com.example.quickcash3130;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;

import org.junit.Before;
import org.junit.Test;

public class DashboardUITest
{
    public ActivityScenario<DashboardActivity> scenario;
    @Before
    public void setup(){
        scenario = ActivityScenario.launch(DashboardActivity.class);
        scenario.onActivity(activity -> {
        });
    }

    @Test
    public void check_if_hide_find_button(){
        onView(withId(R.id.settingsButton)).perform(click());
        onView(withId(R.id.Employer_radio)).perform(click());
        onView(withId(R.id.Find)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

    }
    @Test
    public void check_if_hide_post_button(){
        onView(withId(R.id.settingsButton)).perform(click());
        onView(withId(R.id.Employee_radio)).perform(click());
        onView(withId(R.id.Post)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }
    @Test
    public void check_if_show_message_employer(){
        onView(withId(R.id.settingsButton)).perform(click());
        onView(withId(R.id.Employer_radio)).perform(click());
        onView(withId(R.id.welcomeTextView)).check(matches(withText(containsString(Roles.EMPLOYER.toString()))));
    }
    @Test
    public void check_if_show_message_employee(){
        onView(withId(R.id.settingsButton)).perform(click());
        onView(withId(R.id.Employee_radio)).perform(click());
        onView(withId(R.id.welcomeTextView)).check(matches(withText(containsString(Roles.EMPLOYEE.toString()))));
    }

}
