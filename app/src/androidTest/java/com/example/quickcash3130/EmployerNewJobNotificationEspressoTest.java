package com.example.quickcash3130;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSubstring;

import static org.mockito.Mockito.times;

import androidx.test.core.app.ActivityScenario;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.PostJobActivity;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * test class tests if the notification feature for newly posted nearby jobs is functioning
 */
public class EmployerNewJobNotificationEspressoTest extends EspressoTestInitializer<PostJobActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYER);
    }

    @Override
    protected ActivityScenario<PostJobActivity> getScenario() {
        return ActivityScenario.launch(PostJobActivity.class);
    }

    /**
     * test checks if posting a job correctly sends a notification to nearby employees
     */
    @Test
    public void newJobNotificationSendTest() {
        onView(withId(R.id.inputTitle))
            .perform(typeText("Software Developer"));

        onView(withId(R.id.inputDescription))
            .perform(typeText("You will be developing"));

        onView(withId(R.id.inputCategory))
            .perform(typeText("IT"));

        onView(withId(R.id.inputDuration))
            .perform(typeText("4 months"));

        onView(withSubstring("Add my location"))
            .perform(click());

        Mockito.verify(mockAppNotificationManager, times(1)).sendNotification();
    }
}
