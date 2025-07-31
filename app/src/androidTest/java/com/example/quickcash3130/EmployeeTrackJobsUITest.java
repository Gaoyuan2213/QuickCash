package com.example.quickcash3130;

import static org.junit.Assert.assertNotNull;

import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;

import com.example.quickcash3130.initializer.UIAutomatorTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;

import org.junit.Test;


public class EmployeeTrackJobsUITest extends UIAutomatorTestInitializer {
    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
        defineJobs(FAKE_JOB_DATA);
        defineApplications(FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX].getJobId(), FAKE_APPLICATION_DATA);
    }

    @Test
    public void navigateToMyApplicationsPageTest() throws UiObjectNotFoundException {
        UiObject myApplications = device.findObject(new UiSelector().text("My Applications"));
        assertNotNull("My Applications button not found", myApplications);
        myApplications.click();
        UiObject jobName = device.findObject(new UiSelector().text(FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX].getTitle()));
        assertNotNull("Job 3 is not shown in the job list", jobName);
    }

    @Test
    public void showJobStatusPendingTest() throws UiObjectNotFoundException{
        // this test uses different applications
        defineApplications(FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX_2].getJobId(), FAKE_APPLICATION_DATA_2);

        UiObject myApplications = device.findObject(new UiSelector().text("My Applications"));
        assertNotNull("My Applications button not found", myApplications);
        myApplications.click();
        UiObject status = device.findObject(new UiSelector().text("Pending"));
        assertNotNull("Pending status not displayed", status);
    }

    @Test
    public void showAlreadyAppliedTest() throws UiObjectNotFoundException {
        UiObject myApplications = device.findObject(new UiSelector().text("My Applications"));
        assertNotNull("My Applications button not found", myApplications);
        myApplications.click();
        UiObject job = device.findObject(new UiSelector().text(FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX].getTitle()));
        assertNotNull("Job 3 is not shown in the job list", job);
        job.click();
        UiObject alreadyApplied = device.findObject(new UiSelector().text("Already Applied"));
        assertNotNull("Already applied message not shown", alreadyApplied);
    }
}
