package com.example.quickcash3130;

import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.any;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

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
import com.example.quickcash3130.view.DashboardActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class EmployeeDashboardEspressoTest {
    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;

    @Before
    public void setup() {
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
            callback.resolve(new UserData(
                    "",
                    Username.fromString("Test").unwrap(),
                    Email.fromString("test@test.com").unwrap(),
                    Role.EMPLOYEE
            ));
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

        ActivityScenario<DashboardActivity> scenario = ActivityScenario.launch(DashboardActivity.class);
        scenario.onActivity(activity -> { });
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();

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
