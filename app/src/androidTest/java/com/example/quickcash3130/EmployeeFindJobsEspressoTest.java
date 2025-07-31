package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.contrib.RecyclerViewActions;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.FindJobsActivity;

import org.junit.Test;


/**
 * test class tests the contents of the find jobs page
 */
public class EmployeeFindJobsEspressoTest extends EspressoTestInitializer<FindJobsActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
        defineJobs(FAKE_JOB_DATA);
    }

    @Override
    protected ActivityScenario<FindJobsActivity> getScenario() {
        return ActivityScenario.launch(FindJobsActivity.class);
    }


    /**
     * test checks that no jobs are shown before the search button is clicked
     */
    @Test
    public void employeeFindJobsNoSearchTest() {
        Espresso.closeSoftKeyboard();

        // make sure text stating search does not exist, since have not searched yet
        Espresso.onView(withText("No jobs matched your search"))
                .check(doesNotExist());

        for (int i = 1; i <= 6; i++) {
            Espresso.onView(withText(String.format("Job %d", i)))
                .check(doesNotExist());
        }
    }

    /**
     * test checks that all jobs are shown if the search button is clicked without filters
     */
    @Test
    public void employeeFindJobsNoFiltersTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withText("Search"))
            .perform(click());

        Espresso.onView(withText("6 jobs matched your search"))
                .check(matches(isDisplayed()));

        for (int i = 1; i <= 6; i++) {
            Espresso.onView(withId(R.id.jobRecyclerView))
                .perform(RecyclerViewActions.scrollTo(
                    hasDescendant(withText(String.format("Job %d", i)))
                ));

            Espresso.onView(withText(String.format("Job %d", i)))
                .check(matches(isDisplayed()));
        }
    }

    /**
     * test checks that all jobs are shown if the search button is clicked with a category filter
     */
    @Test
    public void employeeFindJobsCategoryFilterTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.findJobsCategorySelect))
                .perform(click());
        Espresso.onView(withText("Grocery Shopper"))
                .perform(click());

        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("2 jobs matched your search"))
                .check(matches(isDisplayed()));

        for (int i : new int[] { 3, 6 }) {
            Espresso.onView(withId(R.id.jobRecyclerView))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(String.format("Job %d", i)))
                    ));

            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(matches(isDisplayed()));
        }

        for (int i : new int[] { 1, 2, 4, 5 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }

    /**
     * test checks that all jobs are shown if the search button is clicked with a location filter
     */
    @Test
    public void employeeFindJobsLocationFilterTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.findJobsLocationText))
                .perform(typeText("Dalhousie University"));

        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("3 jobs matched your search"))
                .check(matches(isDisplayed()));

        for (int i : new int[] { 1, 3, 5 }) {
            Espresso.onView(withId(R.id.jobRecyclerView))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(String.format("Job %d", i)))
                    ));

            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(matches(isDisplayed()));
        }

        for (int i : new int[] { 2, 4, 6 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }

    /**
     * test checks that all jobs are shown if the search button is clicked with keyword filters
     */
    @Test
    public void employeeFindJobsKeywordsFilterTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.findJobsKeywordsText))
                .perform(typeText("walk dog"));

        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("2 jobs matched your search"))
                .check(matches(isDisplayed()));

        for (int i : new int[] { 2, 6 }) {
            Espresso.onView(withId(R.id.jobRecyclerView))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(String.format("Job %d", i)))
                    ));

            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(matches(isDisplayed()));
        }

        for (int i : new int[] { 1, 3, 4, 5 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }


    /**
     * test checks that all jobs are shown if the search button is clicked with category and location filters
     */
    @Test
    public void employeeFindJobsCategoryAndLocationFiltersTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.findJobsCategorySelect))
                .perform(click());
        Espresso.onView(withText("Grocery Shopper"))
                .perform(click());

        Espresso.onView(withId(R.id.findJobsLocationText))
                .perform(typeText("Dalhousie University"));

        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("1 job matched your search"))
                .check(matches(isDisplayed()));

        for (int i : new int[] { 3 }) {
            Espresso.onView(withId(R.id.jobRecyclerView))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(String.format("Job %d", i)))
                    ));

            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(matches(isDisplayed()));
        }

        for (int i : new int[] { 1, 2, 4, 5, 6 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }

    /**
     * test checks that all jobs are shown if the search button is clicked with category and keywords filters
     */
    @Test
    public void employeeFindJobsCategoryAndKeywordsFiltersTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.findJobsCategorySelect))
                .perform(click());
        Espresso.onView(withText("Grocery Shopper"))
                .perform(click());

        Espresso.onView(withId(R.id.findJobsKeywordsText))
                .perform(typeText("walk dog"));

        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("1 job matched your search"))
                .check(matches(isDisplayed()));

        for (int i : new int[] { 6 }) {
            Espresso.onView(withId(R.id.jobRecyclerView))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(String.format("Job %d", i)))
                    ));

            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(matches(isDisplayed()));
        }

        for (int i : new int[] { 1, 2, 3, 4, 5 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }

    /**
     * test checks that all jobs are shown if the search button is clicked with location and keywords filters
     */
    @Test
    public void employeeFindJobsLocationAndKeywordsFiltersTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.findJobsLocationText))
                .perform(typeText("Dalhousie University"));

        Espresso.onView(withId(R.id.findJobsKeywordsText))
                .perform(typeText("walk"));

        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("1 job matched your search"))
                .check(matches(isDisplayed()));

        for (int i : new int[] { 3 }) {
            Espresso.onView(withId(R.id.jobRecyclerView))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(String.format("Job %d", i)))
                    ));

            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(matches(isDisplayed()));
        }

        for (int i : new int[] { 1, 2, 4, 5, 6 }) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }

    /**
     * test checks that all jobs are shown if the search button is clicked with category, location, and keywords filters
     */
    @Test
    public void employeeFindJobsAllFiltersTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withId(R.id.findJobsCategorySelect))
                .perform(click());
        Espresso.onView(withText("Grocery Shopper"))
                .perform(click());

        Espresso.onView(withId(R.id.findJobsLocationText))
                .perform(typeText("Dalhousie University"));

        Espresso.onView(withId(R.id.findJobsKeywordsText))
                .perform(typeText("walk dog"));

        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("No jobs matched your search"))
                .check(matches(isDisplayed()));

        for (int i = 1; i <= 6; i++) {
            Espresso.onView(withText(String.format("Job %d", i)))
                    .check(doesNotExist());
        }
    }

    /**
     * test checks that clicking the 'use your location?' button correctly enters the location in the filter
     */
    @Test
    public void employeeFindJobsUseYourLocationBtnTest() {
        Espresso.closeSoftKeyboard();

        Espresso.onView(withText("Use your location?"))
                .perform(click());

        Espresso.onView(withId(R.id.findJobsLocationText))
                .check(matches(withText("Dalhousie University")));
    }
}