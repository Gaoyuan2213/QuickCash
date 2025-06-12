package com.example.quickcash3130;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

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
            activity.loadUserRole();

        });
    }
    @Test
    public void checkIfHide_Find_Button(){
        onView(withId(R.id.spinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(Roles.EMPLOYER.toString()))).perform(click());
        onView(withId(R.id.Find)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

    }
    @Test
    public void checkIfShow_message_Employer(){
        onView(withId(R.id.spinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(Roles.EMPLOYER.toString()))).perform(click());
        String message = "Welcome"+ Roles.EMPLOYER;
        onView(withId(R.id.welcomeTextView)).check(matches(withText(message)));
    }
    @Test
    public void checkIfHide_Post_Button(){
        onView(withId(R.id.spinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(Roles.EMPLOYEE.toString()))).perform(click());
        onView(withId(R.id.Post)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

    }
    @Test
    public void checkIfShow_message_Employee(){
        onView(withId(R.id.spinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(Roles.EMPLOYEE.toString()))).perform(click());
        String message = "Welcome"+ Roles.EMPLOYEE;
        onView(withId(R.id.welcomeTextView)).check(matches(withText(message)));
    }
}
