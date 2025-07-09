package com.example.quickcash3130;

import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.view.DashboardActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class EmployerDashboardEspressoTest {

    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;

    @Before
    public void setup() {
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        Mockito.doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(new UserData(
                "",
                Username.fromString("Test").unwrap(),
                Email.fromString("test@test.com").unwrap(),
                Role.EMPLOYER
            ));
            return null;
        }).when(mockFirebaseManager).getUser(any());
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
     * test checks if employer cannot view the 'find a job' button
     */
    @Test
    public void employerCannotViewFindJobBtnTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.findJobBtn))
            .check((matches(not(isDisplayed()))));
    }

    /**
     * test checks if employer cannot view the suggested jobs
     */
    @Test
    public void employerCannotViewSuggestedJobsTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withText("Suggested nearby jobs"))
            .check(doesNotExist());
    }
}