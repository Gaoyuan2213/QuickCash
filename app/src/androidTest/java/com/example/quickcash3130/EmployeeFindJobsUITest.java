package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.cardview.widget.CardView;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.Direction;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash3130.Core.LocationData;
import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.FindJobsManager;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;


public class EmployeeFindJobsUITest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;
    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;

    @Before
    public void setup() {
        User user = new User(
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

        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent intent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
    }

    /**
     * tests if employee can properly navigate to find jobs page
     */
    @Test
    public void employeeCanViewFindJobsPageTest() throws UiObjectNotFoundException {
        UiObject jobSearchBtn = device.findObject(new UiSelector().text("Find a job"));
        jobSearchBtn.clickAndWaitForNewWindow();
        UiObject jobSearchPage = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/findJobsPage"));
        assertTrue("Search page not reached by employee", jobSearchPage.exists());
    }

    /**
     * Test to ensure that the details is navigable to.
     * This test also ensure that the name, description, category, location and duration exists on the job description page.
     */
    @Test
    public void jobDetailsShowsNameDescriptionCategoryAndLocation() {
        UiObject2 postJobBtn = device.wait(Until.findObject(By.text("Find a job")), LAUNCH_TIMEOUT);
        postJobBtn.click();

        UiObject2 searchBtn = device.wait(Until.findObject(By.text("Search")), LAUNCH_TIMEOUT);
        searchBtn.click();

        UiObject2 jobPostingsList = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 job1Posting = jobPostingsList.scrollUntil(Direction.DOWN, Until.findObject(By.text("Job 1")));
        job1Posting.click();

        // Checks all the values are present.
        // Gets the title ID
        assertNotNull("Job NOT FOUND!", device.wait(Until.findObject(By.text("Job 1")), LAUNCH_TIMEOUT));
        // Finds the description
        assertNotNull("Description NOT FOUND!", device.wait(Until.findObject(By.textContains(
                "I have a 2-year old toddler who needs to be watched from 1pm to 4pm every " +
                "Tuesday and Friday. I also have a Pomeranian dog who is very active, so be aware"
        )), LAUNCH_TIMEOUT));
        // Finds the category
        assertNotNull("Category NOT FOUND!", device.wait(Until.findObject(By.textContains("Babysitter")), LAUNCH_TIMEOUT));
        // Finds the listed location
        assertNotNull("Location NOT FOUND!", device.wait(Until.findObject(By.textContains("Bedford")), LAUNCH_TIMEOUT));
        // Finds the duration.
        assertNotNull("Duration NOT FOUND!", device.wait(Until.findObject(By.textContains("6 months")), LAUNCH_TIMEOUT));
        // Finds the "Apply Now" button
        assertNotNull("Can't find \"Apply Now\" button!", device.wait(Until.findObject(By.text("Apply Now")), LAUNCH_TIMEOUT));
    }

    /**
     * test if the 'view on map' button on the job postings page correctly shows the marker on the screen
     */
    @Test
    public void jobPostingViewOnMapTest() {
        UiObject2 findJobBtn = device.wait(Until.findObject(By.text("Find a job")), LAUNCH_TIMEOUT);
        findJobBtn.click();

        UiObject2 searchBtn = device.wait(Until.findObject(By.text("Search")), LAUNCH_TIMEOUT);
        searchBtn.click();

        UiObject2 jobPostingsList = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 job1ViewOnMapBtn = jobPostingsList.scrollUntil(Direction.DOWN, Until.findObject(
                // find the 'view on map' button in the same posting container as Job 1
                By.text("View on Map").hasAncestor(
                    By.res(LAUNCHER_PACKAGE, "jobPostingContainer").hasDescendant(
                            By.text("Job 1")
                    )
                )
        ));
        job1ViewOnMapBtn.click();

        UiObject2 mapMarker = device.wait(Until.findObject(By.descContains("Bedford")), LAUNCH_TIMEOUT);
        mapMarker.click();
        assertNotNull("Map marker was not found", mapMarker);
    }

    /**
     * test if the 'view on map' button on the job details page correctly shows the marker on the screen
     */
    @Test
    public void jobDetailsViewOnMapTest() {
        UiObject2 findJobBtn = device.wait(Until.findObject(By.text("Find a job")), LAUNCH_TIMEOUT);
        findJobBtn.click();

        UiObject2 searchBtn = device.wait(Until.findObject(By.text("Search")), LAUNCH_TIMEOUT);
        searchBtn.click();

        UiObject2 jobPostingsList = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 job1Posting = jobPostingsList.scrollUntil(Direction.DOWN, Until.findObject(By.text("Job 1")));
        job1Posting.click();

        // since there is a button named 'View on Map' on the previous page as well, need to make sure changed pages
        device.wait(Until.hasObject(By.text("Apply Now")), LAUNCH_TIMEOUT);

        UiObject2 viewOnMapBtn = device.findObject(By.text("View on Map"));
        viewOnMapBtn.click();

        UiObject2 mapMarker = device.wait(Until.findObject(By.descContains("Bedford")), LAUNCH_TIMEOUT);
        mapMarker.click();
        assertNotNull("Map marker was not found", mapMarker);
    }
}
