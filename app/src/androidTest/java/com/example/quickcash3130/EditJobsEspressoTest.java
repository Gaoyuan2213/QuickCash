package com.example.quickcash3130;

import android.content.Intent;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;


// Import your TestFirebaseManager and FirebaseManager
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.util.rusttype.Result; // If JobData.newJobData returns Result

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;


// If you have a rule to launch activity, you can use that.
// For simplicity, we'll launch manually in the test.
// import androidx.test.rule.ActivityTestRule;


import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText; // More robust than typeText for pre-filled fields
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import com.example.quickcash3130.controller.firebase.EditJobManager; // For callback types
import com.example.quickcash3130.view.EditJobActivity;

import java.util.Map;

@LargeTest // Good practice for UI tests
@RunWith(AndroidJUnit4.class)
public class EditJobsEspressoTest {

    private final String TEST_JOB_ID = "espressoJobEdit123";
    private final String TEST_EMPLOYER_ID = "espressoEmployerABC";
    private final String INITIAL_TITLE = "Initial Job Title";
    private final String NEW_TITLE_TEXT = "Updated Espresso Job Title";

    private FirebaseManager originalFirebaseManagerInstance;
    private FirebaseManager mockFirebaseManager; // Using Mockito mock for more control


    @Before
    public void setUp() {

        originalFirebaseManagerInstance = FirebaseManager.getInstance(); // Get whatever is there
        mockFirebaseManager = mock(FirebaseManager.class); // Create a Mockito mock
        FirebaseManager.setInstanceToMock(mockFirebaseManager); // Set our Mockito mock

        Result<JobData> initialJobDataResult = JobData.newJobData(
                TEST_JOB_ID, TEST_EMPLOYER_ID, INITIAL_TITLE, "Initial Desc", "Cat", "Dur", null
        );
        JobData initialJob = initialJobDataResult.isOk() ? initialJobDataResult.unwrap() : null;


        doAnswer(invocation -> {
            EditJobManager.FetchJobDetailsCallback callback = invocation.getArgument(1);
            if (initialJob != null) {
                callback.onSuccess(initialJob);
            } else {
                callback.onFailure(new Exception("Mocked getJobDetails failed to create initial job"));
            }
            return null;
        }).when(mockFirebaseManager).getJobDetails(eq(TEST_JOB_ID), any(EditJobManager.FetchJobDetailsCallback.class));

        doAnswer(invocation -> {
            EditJobManager.UpdateJobCallback callback = invocation.getArgument(3); // Arguments: jobId, map, employerId, callback
            callback.onSuccess(); // Simulate successful update
            return null;
        }).when(mockFirebaseManager).updateJob(anyString(), any(Map.class), anyString(), any(EditJobManager.UpdateJobCallback.class));
    }


    @After
    public void tearDown() {

        if (originalFirebaseManagerInstance != null) {
            FirebaseManager.setInstanceToMock(originalFirebaseManagerInstance);
        }

    }

    @Test
    public void editTitleAndClickSave_callsUpdateJob() {

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditJobActivity.class);
        intent.putExtra("JOB_ID_EXTRA", TEST_JOB_ID);
        ActivityScenario<EditJobActivity> scenario = ActivityScenario.launch(intent);


        onView(withId(R.id.editJobTitleEditText))
                .check(matches(withText(INITIAL_TITLE)));


        onView(withId(R.id.editJobTitleEditText))
                .perform(replaceText(NEW_TITLE_TEXT), closeSoftKeyboard());


        onView(withId(R.id.saveJobChangesButton)).perform(click());


        ArgumentCaptor<Map<String, Object>> mapCaptor = ArgumentCaptor.forClass(Map.class);

        verify(mockFirebaseManager, timeout(2000).times(1)).updateJob(
                eq(TEST_JOB_ID),       // Check if the correct job ID was passed
                mapCaptor.capture(),  // Capture the map of updated data
                eq(TEST_EMPLOYER_ID), // Check if the correct employer ID was passed from the initial load
                any(EditJobManager.UpdateJobCallback.class)
        );

        // Optionally, assert the content of the captured map
        Map<String, Object> capturedMap = mapCaptor.getValue();
        Assert.assertEquals("The new title was not passed to updateJob", NEW_TITLE_TEXT, capturedMap.get("title"));

        // Note: This test does NOT verify if the Activity finishes or navigates away.
        // It only checks the interaction with the (mocked) FirebaseManager.
        // To verify activity finishing: scenario.getState() and check for State.DESTROYED
        // but that requires the mock updateJob's onSuccess to actually finish the activity.

        scenario.close(); // Clean up the scenario
    }
}

