package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.any;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.FindJobsManager;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.UserManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;


public class EmployeeFindJobsEspressoTest {

    private FirebaseManager mockFirebaseManager;

    @Before
    public void setup() {
        User user = new User(
                "",
                Username.fromString("Test").unwrap(),
                Email.fromString("test@test.com").unwrap(),
                Role.EMPLOYEE
        );

        List<JobData> jobs = new ArrayList<>();
        jobs.add(new JobData(
                "1",
                "1",
                "Job 1",
                "lorem",
                "Babysitter",
                "duration"
        ));
        jobs.add(new JobData(
                "2",
                "2",
                "Job 1",
                "lorem",
                "Pet Walker",
                "duration"
        ));
        jobs.add(new JobData(
                "3",
                "3",
                "Job 1",
                "lorem",
                "Grocery Shopper",
                "duration"
        ));
        jobs.add(new JobData(
                "4",
                "4",
                "Job 1",
                "lorem",
                "Babysitter",
                "duration"
        ));
        jobs.add(new JobData(
                "5",
                "5",
                "Job 1",
                "lorem",
                "Pet Walker",
                "duration"
        ));
        jobs.add(new JobData(
                "6",
                "6",
                "Job 1",
                "lorem",
                "Grocery Shopper",
                "duration"
        ));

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

        ActivityScenario<FindJobsActivity> scenario = ActivityScenario.launch(FindJobsActivity.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.resetInstance();
    }

    @Test
    public void employeeSearchNoFiltersTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withText("Search"))
                .perform(click());

        Espresso.onView(withText("Job 1")).check(matches(isDisplayed()));
        Espresso.onView(withText("Job 2")).check(matches(isDisplayed()));
        Espresso.onView(withText("Job 3")).check(matches(isDisplayed()));
        Espresso.onView(withText("Job 4")).check(matches(isDisplayed()));
        Espresso.onView(withText("Job 5")).check(matches(isDisplayed()));
        Espresso.onView(withText("Job 6")).check(matches(isDisplayed()));
    }
}
