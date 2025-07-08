package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.controller.firebase.FindJobsManager;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class EmployerPostingsUITest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private static final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;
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

        List<JobApplicationData> applications = new ArrayList<>();
        applications.add(
            JobApplicationData.newJobApplication(
                "id",
                "3",
                "employeeId",
                "Tester",
                "Can you see my application?"
            ).unwrap()
        );

        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);

        Mockito.doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(new UserData(
                    "3",
                    Username.fromString("Test").unwrap(),
                    Email.fromString("test@test.com").unwrap(),
                    Role.EMPLOYER
            ));
            return null;
        }).when(mockFirebaseManager).getUser(any());

        // add a fake application to job 3
        Mockito.doAnswer(invocation -> {
            FindJobsManager.Callback callback = invocation.getArgument(0);
            callback.resolve(jobs);
            return null;
        }).when(mockFirebaseManager).findJobs(any());

        Mockito.doAnswer(invocation -> {
            JobApplicationsManager.GetCallback callback = invocation.getArgument(1);
            callback.resolve(applications);
            return null;
        }).when(mockFirebaseManager).getJobJobApplications(eq("3"), any());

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

    @Test
    public void checkIfEmployerCanViewPostedJobs() throws UiObjectNotFoundException {
        UiObject myJobs = device.findObject(new UiSelector().text("My Jobs"));
        myJobs.click();
        assertTrue("Did not go to postings page", device.findObject(new UiSelector().textContains("My Postings")).exists());
        UiObject postedJob = device.findObject(new UiSelector().text("Job 3"));
        postedJob.click();
        UiObject applicantName = device.findObject(new UiSelector().textContains("Tester"));
        assertTrue("Application name not shown", applicantName.exists());
        UiObject applicantMessage = device.findObject(new UiSelector().textContains("Can you see my application?"));
        assertTrue("Application message not shown", applicantMessage.exists());
    }
}
