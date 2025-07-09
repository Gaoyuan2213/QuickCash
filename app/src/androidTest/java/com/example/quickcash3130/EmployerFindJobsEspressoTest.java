package com.example.quickcash3130;

import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.FindJobsActivity;

import org.junit.Test;


public class EmployerFindJobsEspressoTest extends EspressoTestInitializer<FindJobsActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYER);
    }

    @Override
    protected ActivityScenario<FindJobsActivity> getScenario() {
        return ActivityScenario.launch(FindJobsActivity.class);
    }


    @Test
    public void employerCannotViewFindJobsPageTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.findJobsPage))
            .check(doesNotExist());
    }
}
