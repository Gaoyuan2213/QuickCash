package com.example.quickcash3130;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.Direction;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash3130.initializer.UIAutomatorTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.JobData;

import org.junit.Test;


/**
 * test class tests the functionality of searching for a job
 */
public class EmployeeFindJobsUITest extends UIAutomatorTestInitializer {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
        defineJobs(FAKE_JOB_DATA);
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

        JobData testJob = FAKE_JOB_DATA[0];

        UiObject2 jobPostingsList = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 job1Posting = jobPostingsList.scrollUntil(Direction.DOWN, Until.findObject(By.text(testJob.getTitle())));
        job1Posting.click();

        // Checks all the values are present.
        // Gets the title ID
        assertNotNull("Job NOT FOUND!", device.wait(Until.findObject(By.text(testJob.getTitle())), LAUNCH_TIMEOUT));
        // Finds the description
        assertNotNull("Description NOT FOUND!", device.wait(Until.findObject(By.textContains(testJob.getDescription())), LAUNCH_TIMEOUT));
        // Finds the category
        assertNotNull("Category NOT FOUND!", device.wait(Until.findObject(By.textContains(testJob.getCategory())), LAUNCH_TIMEOUT));
        // Finds the listed location
        assertNotNull("Location NOT FOUND!", device.wait(Until.findObject(By.textContains(testJob.getLocationName())), LAUNCH_TIMEOUT));
        // Finds the duration.
        assertNotNull("Duration NOT FOUND!", device.wait(Until.findObject(By.textContains(testJob.getDuration())), LAUNCH_TIMEOUT));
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

        JobData testJob = FAKE_JOB_DATA[0];

        UiObject2 jobPostingsList = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 job1ViewOnMapBtn = jobPostingsList.scrollUntil(Direction.DOWN, Until.findObject(
                // find the 'view on map' button in the same posting container as Job 1
                By.text("View on Map").hasAncestor(
                    By.res(LAUNCHER_PACKAGE, "jobPostingContainer").hasDescendant(
                            By.text(testJob.getTitle())
                    )
                )
        ));
        job1ViewOnMapBtn.click();

        UiObject2 mapMarker = device.wait(Until.findObject(By.descContains(testJob.getLocationName())), LAUNCH_TIMEOUT);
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

        JobData testJob = FAKE_JOB_DATA[0];

        UiObject2 jobPostingsList = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 job1Posting = jobPostingsList.scrollUntil(Direction.DOWN, Until.findObject(By.text(testJob.getTitle())));
        job1Posting.click();

        // since there is a button named 'View on Map' on the previous page as well, need to make sure changed pages
        device.wait(Until.hasObject(By.text("Apply Now")), LAUNCH_TIMEOUT);

        UiObject2 viewOnMapBtn = device.findObject(By.text("View on Map"));
        viewOnMapBtn.click();

        UiObject2 mapMarker = device.wait(Until.findObject(By.descContains(testJob.getLocationName())), LAUNCH_TIMEOUT);
        mapMarker.click();
        assertNotNull("Map marker was not found", mapMarker);
    }
}
