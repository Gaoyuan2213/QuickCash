package com.example.quickcash3130;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSubstring;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;

import androidx.test.core.app.ActivityScenario;

import com.example.quickcash3130.controller.firebase.PostJobManager;
import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.PostJobActivity;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * test class tests if the notification feature for newly posted nearby jobs is functioning
 */
public class EmployerNewJobNotificationEspressoTest extends EspressoTestInitializer<PostJobActivity> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYER);

        // call the callback with the constructed job when posted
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
            callback.resolve(fakeJob);

            return null;
        }).when(mockFirebaseManager).postJob(anyString(), anyString(), anyString(), anyString(), any(), any());
    }

    @Override
    protected ActivityScenario<PostJobActivity> getScenario() {
        return ActivityScenario.launch(PostJobActivity.class);
    }

    /**
     * test checks if posting a job correctly sends a notification to nearby employees
     */
    @Test
    public void newJobNotificationSendTest() {
        onView(withId(R.id.inputTitle))
            .perform(typeText("Software Developer"));

        onView(withId(R.id.inputDescription))
            .perform(typeText("You will be developing"));

        onView(withId(R.id.inputDuration))
            .perform(typeText("4 months"));

        closeSoftKeyboard();

        onView(withId(R.id.inputCategory))
                .perform(click());
        onView(withText("Miscellaneous"))
                .perform(click());

        onView(withSubstring("Add my location"))
            .perform(click());

        onView(withSubstring("Post Job"))
            .perform(click());

        Mockito.verify(mockAppNotificationManager, times(1)).sendNotification(
            any(),
            argThat(job ->
                job.getTitle().equals("Software Developer") &&
                job.getDescription().equals("You will be developing") &&
                job.getCategory().equals("Miscellaneous") &&
                job.getDuration().equals("4 months") &&
                job.getLocationName().equals(FAKE_LOCATION.getName())
            ),
            any()
        );
    }
}
