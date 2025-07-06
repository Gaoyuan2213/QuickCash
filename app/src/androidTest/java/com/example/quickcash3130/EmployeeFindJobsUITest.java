package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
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
            "lorem",
            "Babysitter",
            "duration"
        ));
        jobs.add(new JobData(
            "2",
            "2",
            "Job 2",
            "lorem",
            "Pet Walker",
            "duration"
        ));
        jobs.add(new JobData(
            "3",
            "3",
            "Job 3",
            "lorem",
            "Grocery Shopper",
            "duration"
        ));
        jobs.add(new JobData(
            "4",
            "4",
            "Job 4",
            "lorem",
            "Babysitter",
            "duration"
        ));
        jobs.add(new JobData(
            "5",
            "5",
            "Job 5",
            "lorem",
            "Pet Walker",
            "duration"
        ));
        jobs.add(new JobData(
            "6",
            "6",
            "Job 6",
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
     * test if the 'view on map' button is reachable
     */
    @Test
    public void testViewButtonWorks() {
        UiObject2 findJobBtn = device.wait(Until.findObject(By.text("Find a job")), LAUNCH_TIMEOUT);
        findJobBtn.click();

        UiObject2 searchBtn = device.wait(Until.findObject(By.text("Search")), LAUNCH_TIMEOUT);
        searchBtn.click();

        UiObject2 recyclerCards = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 firstCard = recyclerCards.getChildren().get(0);

        firstCard.click();

        UiObject2 viewOnMap = device.wait(Until.findObject(By.text("View on Map")), LAUNCH_TIMEOUT);
        String viewOnMapResId = viewOnMap.getResourceName();

        // // With this uncommented, the test passes.
        // // This implies the check for a new screen does work.
        // device.pressBack(); // Don't uncomment!

        // Ensures that the view is different before & after clicking "View on Map"
        assertNull("We can still see the \"View on Map\" button (likely didn't change activities!)",
                device.wait(Until.findObject(By.res(viewOnMapResId)), LAUNCH_TIMEOUT)
        );
    }
}
