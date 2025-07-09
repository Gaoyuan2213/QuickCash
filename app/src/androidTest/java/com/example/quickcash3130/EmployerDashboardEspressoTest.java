package com.example.quickcash3130;

import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.DashboardActivity;

import org.junit.Test;


/**
 * test class tests the contents of the employer dashboard
 */
public class EmployerDashboardEspressoTest extends EspressoTestInitializer<DashboardActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYER);
    }

    @Override
    protected ActivityScenario<DashboardActivity> getScenario() {
        return ActivityScenario.launch(DashboardActivity.class);
    }


    /**
     * test checks if employer cannot view the 'find a job' button
     */
    @Test
    public void employerCannotViewFindJobBtnTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.findJobBtn))
            .check((matches(not(isDisplayed()))));
    }

    /**
     * test checks if employer cannot view the suggested jobs
     */
    @Test
    public void employerCannotViewSuggestedJobsTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withText("Suggested nearby jobs"))
            .check(doesNotExist());
    }
}