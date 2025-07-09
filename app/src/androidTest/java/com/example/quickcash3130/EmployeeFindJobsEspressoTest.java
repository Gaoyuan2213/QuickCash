package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.any;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.contrib.RecyclerViewActions;

import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.controller.firebase.FindJobsManager;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.view.FindJobsActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;


public class EmployeeFindJobsEspressoTest {

    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;

    @Before
    public void setup() {
        UserData user = new UserData(
                "",
                Username.fromString("Test").unwrap(),
                Email.fromString("test@test.com").unwrap(),
                Role.EMPLOYEE
        );

        List<JobData> jobs = new ArrayList<>();
        jobs.add(
                JobData.newJobData(
                        "1",
                        "1",
                        "Job 1",
                        "I have a 2-year old toddler who needs to be watched from 1pm to 4pm every " +
                                "Tuesday and Friday. I also have a Pomeranian dog who is very active, so be aware",
                        "Babysitter",
                        "6 months",
                        new LocationData(
                                44.721275,
                                -63.707527,
                                "Bedford"
                        )
                ).unwrap()
        );
        jobs.add(
                JobData.newJobData(
                        "2",
                        "2",
                        "Job 2",
                        "I have a pet German Shepherd dog who needs to go out on a walk twice a day. " +
                                "I am able to do most morning walks, but night walks I am sometimes unable to go " +
                                "and so would love some help. Any time from 4pm to 8pm would get great, a 1km course.",
                        "Pet Walker",
                        "1 year",
                        new LocationData(
                                45.344850,
                                -63.299531,
                                "Truro"
                        )
                ).unwrap()
        );
        jobs.add(
                JobData.newJobData(
                        "3",
                        "3",
                        "Job 3",
                        "I would like someone to do my weekly grocery shopping for me, I live walking distance " +
                                "from a grocery store and so it would not be too difficult. I will provide a list of what I " +
                                "need that week. Any time would work as long as you are consistent every week.",
                        "Grocery Shopper",
                        "1 month",
                        new LocationData(
                                44.636420,
                                -63.591188,
                                "Dalhousie University"
                        )
                ).unwrap()
        );
        jobs.add(
                JobData.newJobData(
                        "4",
                        "4",
                        "Job 4",
                        "I have twins, 6 months old, who need to be watched while I go shopping (twice a week). " +
                                "They're normally asleep, so it isn't a difficult task, I just need you to make sure they don't run away.",
                        "Babysitter",
                        "1 month",
                        new LocationData(
                                45.346262,
                                -73.421105,
                                "Montreal"
                        )
                ).unwrap()
        );
        jobs.add(
                JobData.newJobData(
                        "5",
                        "5",
                        "Job 5",
                        "I have a pet chicken who needs to be waked every other day. He has a favorite " +
                                "300 meter course so I would like you to follow that. Times are flexible ",
                        "Pet Walker",
                        "2 months",
                        new LocationData(
                                44.667293,
                                -63.570086,
                                "Dartmouth"
                        )
                ).unwrap()
        );
        jobs.add(
                JobData.newJobData(
                        "6",
                        "6",
                        "Job 6",
                        "I have a pet dog who is very active, and so I would like someone to do " +
                                "shopping for him. I need a new bag of dog food every week, and occasionally " +
                                "a new harness or leash to talk him on walks.",
                        "Grocery Shopper",
                        "indefinite",
                        new LocationData(
                                21.174285,
                                -77.370428,
                                "Cuba"
                        )
                ).unwrap()
        );

        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);

        Mockito.doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(user);
            return null;
        }).when(mockFirebaseManager).getUser(any());

        Mockito.doAnswer(invocation -> {
            FindJobsManager.Callback callback = invocation.getArgument(0);
            callback.resolve(jobs);
            return null;
        }).when(mockFirebaseManager).findJobs(any());

        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        mockLocationPermissionManager = Mockito.mock(LocationPermissionManager.class);
        Mockito.doAnswer(invocation -> {
            LocationPermissionManager.Listener listener = invocation.getArgument(0);
            listener.invoke(new LocationData(44.636420, -63.591188, "Dalhousie University"));
            return null;
        }).when(mockLocationPermissionManager).getLocation(any());
        LocationPermissionManager.setInstanceToMock(mockLocationPermissionManager);

        ActivityScenario<FindJobsActivity> scenario = ActivityScenario.launch(FindJobsActivity.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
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

        Espresso.onView(withId(R.id.findJobsCategoryText))
                .perform(typeText("Grocery Shopper"));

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

        Espresso.onView(withId(R.id.findJobsCategoryText))
                .perform(typeText("Grocery Shopper"));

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

        Espresso.onView(withId(R.id.findJobsCategoryText))
                .perform(typeText("Grocery Shopper"));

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

        Espresso.onView(withId(R.id.findJobsCategoryText))
                .perform(typeText("Grocery Shopper"));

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