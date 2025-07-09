package com.example.quickcash3130;


import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;

import androidx.test.core.app.ActivityScenario;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.Direction;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.initializer.UIAutomatorTestInitializer;
import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.PostJobManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.view.PostJobActivity;
import com.google.firebase.firestore.auth.User;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PostJobUITest extends UIAutomatorTestInitializer {

    private List<JobData> jobs; // define list here so that can mutate and add job


    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYER);

        jobs = new ArrayList<>(Arrays.asList(FAKE_JOB_DATA));
        defineJobs(jobs);

        Mockito.doAnswer(invocation -> {
            JobData fakeJob = JobData.newJobData(
                "fakeJobId",
                FAKE_USER_ID,
                invocation.getArgument(0),
                invocation.getArgument(1),
                invocation.getArgument(2),
                invocation.getArgument(3),
                invocation.getArgument(4)
            ).unwrap();
            PostJobManager.Callback callback = invocation.getArgument(5);

            jobs.add(fakeJob);
            callback.resolve();

            return null;
        }).when(mockFirebaseManager).postJob(anyString(), anyString(), anyString(), anyString(), any(), any());
    }

    @Test
    public void postNewJobTest() throws UiObjectNotFoundException {
        UiObject postJobBtn = device.findObject(new UiSelector().text("Post a job"));
        postJobBtn.clickAndWaitForNewWindow();

        UiObject inputTitle = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/inputTitle"));
        inputTitle.setText("Software Developer");

        UiObject inputDescription = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/inputDescription"));
        inputDescription.setText("You will be developing");

        UiObject inputCategory = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/inputCategory"));
        inputCategory.setText("IT");

        UiObject inputDuration = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/inputDuration"));
        inputDuration.setText("4 months");

        UiObject addLocationBtn = device.findObject(new UiSelector().textContains("Add my location"));
        addLocationBtn.click();

        UiObject submitBtn = device.findObject(new UiSelector().text("Post Job"));
        submitBtn.clickAndWaitForNewWindow();

        UiObject myJobsBtn = device.findObject(new UiSelector().text("My Jobs"));
        myJobsBtn.clickAndWaitForNewWindow();

        UiObject2 jobPostingsList = device.findObject(By.res(LAUNCHER_PACKAGE, "recyclerViewJobs"));
        UiObject2 newJobPosting = jobPostingsList.scrollUntil(Direction.DOWN, Until.findObject(By.text("Software Developer")));
        assertNotNull("Could not find newly posted job posting", newJobPosting);
    }
}
