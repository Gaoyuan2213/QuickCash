package com.example.quickcash3130;

import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.uiautomator.By;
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
        jobs.add(new JobData(
                "1",
                "1",
                "Job 1",
                "I have a 2-year old toddler who needs to be watched from 1pm to 4pm every " +
                        "Tuesday and Friday. I also have a Pomeranian dog who is very active, so be aware",
                "Babysitter",
                "duration",
                44.721275,
                -63.707527,
                "Bedford"
        ));
        jobs.add(new JobData(
                "2",
                "2",
                "Job 2",
                "I have a pet German Shepherd dog who needs to go out on a walk twice a day. " +
                        "I am able to do most morning walks, but night walks I am sometimes unable to go " +
                        "and so would love some help. Any time from 4pm to 8pm would get great, a 1km course.",
                "Pet Walker",
                "duration",
                45.344850,
                -63.299531,
                "Truro"
        ));
        jobs.add(new JobData(
                "3",
                "3",
                "Job 3",
                "I would like someone to do my weekly grocery shopping for me, I live walking distance " +
                        "from a grocery store and so it would not be too difficult. I will provide a list of what I " +
                        "need that week. Any time would work as long as you are consistent every week.",
                "Grocery Shopper",
                "duration",
                44.636420,
                -63.591188,
                "Dalhousie University"
        ));
        jobs.add(new JobData(
                "4",
                "4",
                "Job 4",
                "I have twins, 6 months old, who need to be watched while I go shopping (twice a week). " +
                        "They're normally asleep, so it isn't a difficult task, I just need you to make sure they don't run away.",
                "Babysitter",
                "duration",
                45.346262,
                -73.421105,
                "Montreal"
        ));
        jobs.add(new JobData(
                "5",
                "5",
                "Job 5",
                "I have a pet chicken who needs to be waked every other day. He has a favorite " +
                        "300 meter course so I would like you to follow that. Times are flexible ",
                "Pet Walker",
                "duration",
                44.667293,
                -63.570086,
                "Dartmouth"
        ));
        jobs.add(new JobData(
                "6",
                "6",
                "Job 6",
                "I have a pet dog who is very active, and so I would like someone to do " +
                        "shopping for him. I need a new bag of dog food every week, and occasionally " +
                        "a new harness or leash to talk him on walks.",
                "Grocery Shopper",
                "duration",
                21.174285,
                -77.370428,
                "Cuba"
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

        mockLocationPermissionManager = Mockito.mock(LocationPermissionManager.class);
        Mockito.doAnswer(invocation -> {
            LocationPermissionManager.Listener listener = invocation.getArgument(0);
            listener.invoke(new LocationData(0.0, 0.0, "Test Ave"));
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
        FirebaseManager.resetInstance();
        LocationPermissionManager.resetInstance();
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

        UiObject2 recyclerCards = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 firstCard = recyclerCards.getChildren().get(0);

        firstCard.click();

        // Checks all the values are present.
        // Gets the title ID
        assertNotNull("Job NOT FOUND!", device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobTitleText")), LAUNCH_TIMEOUT));
        // Finds the description
        assertNotNull("Description NOT FOUND!", device.wait(Until.findObject(By.textContains("Description")), LAUNCH_TIMEOUT));
        // Finds the category
        assertNotNull("Category NOT FOUND!", device.wait(Until.findObject(By.textContains("Category")), LAUNCH_TIMEOUT));
        // Finds the listed location
        assertNotNull("Location NOT FOUND!", device.wait(Until.findObject(By.textContains("Location")), LAUNCH_TIMEOUT));
        // Finds the duration.
        assertNotNull("Duration NOT FOUND!", device.wait(Until.findObject(By.textContains("Duration")), LAUNCH_TIMEOUT));
        // Finds the "Apply Now" button
        assertNotNull("Can't find \"Apply Now\" button!", device.wait(Until.findObject(By.textContains("Apply Now")), LAUNCH_TIMEOUT));
    }

    /**
     * test if the 'view on map' button on the job postings page correctly shows the marker on the screen
     */
    @Test
    public void jobPostingViewOnMapTest() throws UiObjectNotFoundException {
        UiObject findJobBtn = device.findObject(new UiSelector().text("Find a job"));
        findJobBtn.clickAndWaitForNewWindow();

        UiObject searchBtn = device.findObject(new UiSelector().text("Search"));
        searchBtn.click();

        UiScrollable jobsScrollList = new UiScrollable(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/jobRecyclerView"));
        UiObject job1Posting = jobsScrollList.getChildByText(new UiSelector().className(LinearLayout.class), "Job 1", true);

        UiObject job1ViewOnMap = job1Posting.getChild(new UiSelector().text("View on Map"));
        job1ViewOnMap.clickAndWaitForNewWindow();

        UiObject mapMarker = device.findObject(new UiSelector().description("Bedford"));
        mapMarker.click();
        assertNotNull("Map marker was not found", mapMarker);
    }

    /**
     * test if the 'view on map' button on the job details page correctly shows the marker on the screen
     */
    @Test
    public void jobDetailsViewOnMapTest() throws UiObjectNotFoundException {
        UiObject findJobBtn = device.findObject(new UiSelector().text("Find a job"));
        findJobBtn.clickAndWaitForNewWindow();

        UiObject searchBtn = device.findObject(new UiSelector().text("Search"));
        searchBtn.click();

        UiScrollable jobsScrollList = new UiScrollable(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/jobRecyclerView"));
        UiObject job1Posting = jobsScrollList.getChildByText(new UiSelector().className(LinearLayout.class), "Job 1", true);
        job1Posting.clickAndWaitForNewWindow();

        UiObject viewOnMap = device.findObject(new UiSelector().text("View on Map"));
        viewOnMap.clickAndWaitForNewWindow();

        UiObject mapMarker = device.findObject(new UiSelector().descriptionContains("Bedford"));
        mapMarker.click();
        assertNotNull("Map marker was not found", mapMarker);
    }
}
