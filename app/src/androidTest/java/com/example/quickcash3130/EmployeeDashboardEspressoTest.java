package com.example.quickcash3130;

import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.DashboardActivity;

import org.junit.Test;


/**
 * test class tests the contents on the employee dashboard
 */
public class EmployeeDashboardEspressoTest extends EspressoTestInitializer<DashboardActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
        defineJobs(FAKE_JOB_DATA);
    }

    @Override
    protected ActivityScenario<DashboardActivity> getScenario() {
        return ActivityScenario.launch(DashboardActivity.class);
    }

    /**
     * test checks if employee sees the correct suggested jobs
     */
    @Test
    public void employeeSuggestedJobsTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withText("Suggested nearby jobs:"))
                .check(matches(isDisplayed()));

        // jobs 1, 3, and 5 are the 3 most nearby jobs, the other 3 are not nearby

        for (int i : new int[] { 1, 3, 5 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(matches(isDisplayed()));
        }

        for (int i : new int[] { 2, 4, 6 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }
}
