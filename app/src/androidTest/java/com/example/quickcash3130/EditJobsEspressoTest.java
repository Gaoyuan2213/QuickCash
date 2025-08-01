package com.example.quickcash3130;

import android.content.Intent;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.model.JobData;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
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

import com.example.quickcash3130.controller.firebase.EditJobManager;
import com.example.quickcash3130.view.EditJobActivity;

import java.util.Map;

@LargeTest
@RunWith(AndroidJUnit4.class)
public class EditJobsEspressoTest {

    private static final String TEST_JOB_ID = "espressoJobEdit123";
    private static final String TEST_EMPLOYER_ID = "espressoEmployerABC";
    private static final String INITIAL_TITLE = "Initial Job Title";
    private static final String NEW_TITLE_TEXT = "Updated Espresso Job Title";
    private FirebaseManager mockFirebaseManager;

    @Before
    public void setUp() {

        FirebaseManager.dropInstance();

        mockFirebaseManager = mock(FirebaseManager.class);
        FirebaseManager.setInstanceToMock(mockFirebaseManager);


        JobData initialJob = JobData.newJobData(
                TEST_JOB_ID, TEST_EMPLOYER_ID, INITIAL_TITLE, "Initial Desc", "Cat", "Dur", null
        ).unwrap();

        doAnswer(invocation -> {
            EditJobManager.FetchJobDetailsCallback callback = invocation.getArgument(1);

            callback.onSuccess(initialJob);
            return null;
        }).when(mockFirebaseManager).getJobDetails(eq(TEST_JOB_ID), any(EditJobManager.FetchJobDetailsCallback.class));

        doAnswer(invocation -> {
            EditJobManager.UpdateJobCallback callback = invocation.getArgument(3);
            callback.onSuccess();
            return null;
        }).when(mockFirebaseManager).updateJob(anyString(), any(Map.class), anyString(), any(EditJobManager.UpdateJobCallback.class));
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
    }

    @Test
    public void editTitleAndClickSaveCallsUpdateJobTest() {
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
                eq(TEST_JOB_ID),
                mapCaptor.capture(),
                eq(TEST_EMPLOYER_ID),
                any(EditJobManager.UpdateJobCallback.class)
        );

        Map<String, Object> capturedMap = mapCaptor.getValue();
        Assert.assertEquals("The new title was not passed to updateJob", NEW_TITLE_TEXT, capturedMap.get("title"));

        scenario.close();
    }
}
