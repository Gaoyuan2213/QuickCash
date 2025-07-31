package com.example.quickcash3130;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import android.util.Log;

import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;

import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.initializer.UIAutomatorTestInitializer;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;

import org.junit.Test;
import org.mockito.Mockito;


/**
 * test class tests the functionality of an employer viewing their job postings
 */
public class EmployerPostingsUITest extends UIAutomatorTestInitializer {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYER);
        defineJobs(FAKE_JOB_DATA);
        defineApplications(FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX].getJobId(), FAKE_APPLICATION_DATA);

        // change the user to have the same user ID as the job posting's employer, so that it shows up
        final String USER_ID = FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX].getEmployerId();
        Mockito.when(mockFirebaseManager.getUserId()).thenReturn(USER_ID);
        Mockito.doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(new UserData(
                USER_ID,
                FAKE_USER_NAME,
                FAKE_USER_EMAIL,
                Role.EMPLOYER
            ));
            return null;
        }).when(mockFirebaseManager).getUser(any());
    }

    /**
     * test checks if the employer can view the jobs they have posted
     * @throws UiObjectNotFoundException if the elements are not found
     */
    @Test
    public void employerCanViewPostedJobsTest() throws UiObjectNotFoundException {
        UiObject myJobs = device.findObject(new UiSelector().text("My Jobs"));
        myJobs.click();

        JobApplicationData testApplication = FAKE_APPLICATION_DATA[0];
        JobData testJob = FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX];
        Log.d("AA", testJob.getJobId());

        assertTrue("Did not go to postings page", device.findObject(new UiSelector().textContains("My Postings")).exists());
        UiObject postedJob = device.findObject(new UiSelector().text(testJob.getTitle()));
        postedJob.click();
        UiObject applicantName = device.findObject(new UiSelector().textContains(testApplication.getEmployeeName()));
        assertTrue("Application name not shown", applicantName.exists());
        UiObject applicantMessage = device.findObject(new UiSelector().textContains(testApplication.getMessage()));
        assertTrue("Application message not shown", applicantMessage.exists());
    }
}
