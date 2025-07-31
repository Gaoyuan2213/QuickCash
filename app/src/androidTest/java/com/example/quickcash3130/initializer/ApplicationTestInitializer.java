package com.example.quickcash3130.initializer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import android.util.Log;

import com.example.quickcash3130.controller.firebase.EditJobManager;
import com.example.quickcash3130.controller.firebase.FindJobsManager;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.JobApplicationsManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.controller.notification.AppNotificationManager;
import com.example.quickcash3130.model.JobApplicationData;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;

import org.junit.After;
import org.junit.Before;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * helper class implements mock functionality into tests, to be inherited
 */
public abstract class ApplicationTestInitializer {
    protected FirebaseManager mockFirebaseManager;
    protected LocationPermissionManager mockLocationPermissionManager;
    protected AppNotificationManager mockAppNotificationManager;


    // fake user data
    protected  static final String FAKE_USER_ID = "user1";
    protected static final Username FAKE_USER_NAME = Username.fromString("Test").unwrap();
    protected static final Email FAKE_USER_EMAIL = Email.fromString("test@test.com").unwrap();


    // fake job data
    protected static final JobData[] FAKE_JOB_DATA = new JobData[] {
            JobData.newJobData(
                    "job1",
                    "employer1",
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
            ).unwrap(),
            JobData.newJobData(
                    "job2",
                    "employer2",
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
            ).unwrap(),
            JobData.newJobData(
                    "job3",
                    "employer3",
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
            ).unwrap(),
            JobData.newJobData(
                    "job4",
                    "employer4",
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
            ).unwrap(),
            JobData.newJobData(
                    "job5",
                    "employer5",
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
            ).unwrap(),
            JobData.newJobData(
                    "job6",
                    "employer6",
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
    };


    // fake application data
    protected static final int FAKE_APPLICATION_JOB_INDEX = 2;
    protected static final JobApplicationData[] FAKE_APPLICATION_DATA = {
            JobApplicationData.newJobApplication(
                    "id",
                    FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX].getJobId(),
                    FAKE_USER_ID,
                    "Tester",
                    "Can you see my application?"
            ).unwrap()
    };

    // fake application data 2
    protected static final int FAKE_APPLICATION_JOB_INDEX_2 = 3;
    protected static final JobApplicationData[] FAKE_APPLICATION_DATA_2 = {
            JobApplicationData.newJobApplication(
                    "id",
                    FAKE_JOB_DATA[FAKE_APPLICATION_JOB_INDEX_2].getJobId(),
                    FAKE_USER_ID,
                    "Tester",
                    "Can you see this application?"
            ).unwrap()
    };


    // fake location data
    protected static final LocationData FAKE_LOCATION =
            new LocationData(44.636420, -63.591188, "Dalhousie University");


    @Before
    public final void setupMocks() {
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        mockLocationPermissionManager = Mockito.mock(LocationPermissionManager.class);
        LocationPermissionManager.setInstanceToMock(mockLocationPermissionManager);

        mockAppNotificationManager = Mockito.mock(AppNotificationManager.class);
        AppNotificationManager.setInstanceToMock(mockAppNotificationManager);

        // define the user to be logged out at default
        defineLoggedOut();

        // define the default location as the above defined location
        defineLocation(FAKE_LOCATION);

        // define the default behavior for app notifications
        defineAppNotifications();

        // define using the custom-implemented definitions from the implementor
        defineMocks();
    }

    @After
    public final void tearDownMocks() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
        AppNotificationManager.dropInstance();
    }

    /**
     * method allows the implementor to add more define the logic for the mocks
     */
    protected abstract void defineMocks();


    /**
     * method mocks the Firebase auth to be in a signed out state
     */
    protected final void defineLoggedOut() {
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(false);
        Mockito.doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.reject(new Exception("User not logged in"));
            return null;
        }).when(mockFirebaseManager).getUser(any());
    }


    /**
     * method mocks the Firebase auth to be signed in as the given role
     * @param role the role of the fake user
     */
    protected final void defineLoggedIn(Role role) {
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        Mockito.when(mockFirebaseManager.getUserEmail()).thenReturn(FAKE_USER_EMAIL.getInner());
        Mockito.when(mockFirebaseManager.getUserId()).thenReturn(FAKE_USER_ID);
        Mockito.doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(new UserData(FAKE_USER_ID, FAKE_USER_NAME, FAKE_USER_EMAIL, role));
            return null;
        }).when(mockFirebaseManager).getUser(any());
    }


    /**
     * method mocks the Firebase to have fake jobs to a given list of jobs
     * @param jobs the list of jobs to return
     */
    protected final void defineJobs(List<JobData> jobs) {
        Mockito.doAnswer(invocation -> {
            FindJobsManager.Callback callback = invocation.getArgument(0);
            callback.resolve(jobs);
            return null;
        }).when(mockFirebaseManager).findJobs(any());

        Mockito.doAnswer(invocation -> {
            EditJobManager.FetchJobsCallback callback = invocation.getArgument(0);
            String uid = mockFirebaseManager.getUserId();
            callback.onSuccess(jobs.stream().filter(job -> job.getEmployerId().equals(uid)).collect(Collectors.toList()));
            return null;
        }).when(mockFirebaseManager).getJobsForCurrentEmployer(any());
    }

    /**
     * method mocks the Firebase to have fake jobs to a given array of jobs
     * @param jobs the array of jobs to return
     */
    protected final void defineJobs(JobData[] jobs) {
        defineJobs(Arrays.asList(jobs));
    }

    /**
     * method mocks the Firebase to have fake job applications to a given list of applications
     * assumes that all the applications are of the given job
     * @param jobId the ID of the job to mock for
     * @param applications the list of applications to return
     */
    protected final void defineApplications(String jobId, List<JobApplicationData> applications) {
        Mockito.doAnswer(invocation -> {
            JobApplicationsManager.GetCallback callback = invocation.getArgument(1);
            callback.resolve(applications);
            return null;
        }).when(mockFirebaseManager).getJobJobApplications(eq(jobId), any());

        Mockito.doAnswer(invocation -> {
            JobApplicationsManager.GetCallback callback = invocation.getArgument(0);
            String uid = mockFirebaseManager.getUserId();
            callback.resolve(applications.stream().filter(app -> app.getEmployeeId().equals(uid)).collect(Collectors.toList()));
            return null;
        }).when(mockFirebaseManager).getEmployeeJobApplications(any());
    }

    /**
     * method mocks the Firebase to have fake job applications to a given array of applications
     * assumes that all the applications are of the given job
     * @param jobId the ID of the job to mock for
     * @param applications the array of applications to return
     */
    protected final void defineApplications(String jobId, JobApplicationData[] applications) {
        defineApplications(jobId, Arrays.asList(applications));
    }

    /**
     * method mocks the Location manager to return a given location
     */
    protected final void defineLocation(LocationData location) {
        Mockito.doAnswer(invocation -> {
            LocationPermissionManager.Listener listener = invocation.getArgument(0);
            listener.invoke(location);
            return null;
        }).when(mockLocationPermissionManager).getLocation(any());

        Mockito.doAnswer(invocation -> {
            LocationPermissionManager.Listener listener = invocation.getArgument(2);
            listener.invoke(location);
            return null;
        }).when(mockLocationPermissionManager).getLocationWithPermission(any(), any(), any());

        Mockito.when(mockLocationPermissionManager.getLocationLastFound()).thenReturn(location);
    }

    /**
     * method initiates the app notification manager to essentially do nothing, other than
     *    the isNearby() method which relies on the LocationManager to calculate distance,
     *    and itself should not be mocked
     */
    protected final void defineAppNotifications() {
        Mockito.when(mockAppNotificationManager.isNearby(any(), any())).thenCallRealMethod();
    }
}
