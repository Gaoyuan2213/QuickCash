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

import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;

import com.example.quickcash3130.Core.FirebaseManager;
import com.example.quickcash3130.Core.UserAttributes.Role;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import org.mockito.Mockito;

public class DashboardUITest {
    private ActivityScenario<DashboardActivity> scenario;

    @Before
    public void setUp() {
        FirebaseManager mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.getUserId()).thenReturn("1p3MJQu9FeOm5s7aLY27HXN2FE32");
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        scenario = ActivityScenario.launch(DashboardActivity.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.resetInstance();
    }

    @Test
    public void check_if_hide_find_button(){
        onView(withId(R.id.settingsBtn)).perform(click());
        onView(withId(R.id.Select_role)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("EMPLOYER"))).perform(click());
        onView(withId(R.id.Find)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void check_if_hide_post_button(){
        onView(withId(R.id.settingsBtn)).perform(click());
        onView(withId(R.id.Select_role)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("EMPLOYEE"))).perform(click());
        onView(withId(R.id.Post)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void check_if_show_message_employer(){
        onView(withId(R.id.settingsBtn)).perform(click());
        onView(withId(R.id.Select_role)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("EMPLOYER"))).perform(click());
        onView(withId(R.id.welcomeTextView)).check(matches(withText(containsString(Role.EMPLOYER.toString()))));
    }

    @Test
    public void check_if_show_message_employee(){
        onView(withId(R.id.settingsBtn)).perform(click());
        onView(withId(R.id.Select_role)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("EMPLOYEE"))).perform(click());
        onView(withId(R.id.welcomeTextView)).check(matches(withText(containsString(Role.EMPLOYEE.toString()))));
    }
}
