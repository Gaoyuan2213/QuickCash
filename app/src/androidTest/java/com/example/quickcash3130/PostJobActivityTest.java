package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;

public class PostJobActivityTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent appIntent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        context.startActivity(appIntent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    /**
     * Test to ensure that the details is navigable to.
     * This test also ensure that the name, description, category, location and duration exists on the job description page.
     */
    public void jobDetailsShowsNameDescriptionCategoryAndLocation() throws UiObjectNotFoundException {

        // Navigates to the page.
        UiObject emailInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/emailInputField"));
        emailInput.setText("email@email.com");

        UiObject passwordInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/passwordInputField"));
        passwordInput.setText("Password1!");

        UiObject2 loginBtn = device.wait(Until.findObject(By.text("Login")), LAUNCH_TIMEOUT);
        loginBtn.click();

        UiObject2 postJobBtn = device.wait(Until.findObject(By.text("Find a job")), LAUNCH_TIMEOUT);
        postJobBtn.click();

        UiObject2 recyclerCards = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 firstCard = recyclerCards.getChildren().get(0);

        firstCard.click();

        // Checks all the values are present.

        // Gets the title ID
        assertNotNull("Job NOT FOUND!", device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobTitleText")), LAUNCH_TIMEOUT));
        // Finds the description
        assertNotNull("Description NOT FOUND!", device.wait(Until.findObject(By.textContains("Description")), LAUNCH_TIMEOUT));
        // Finds the category
        assertNotNull("Category NOT FOUND!", device.wait(Until.findObject(By.textContains("Category")), LAUNCH_TIMEOUT));
        // Finds the listed location
        assertNotNull("Location NOT FOUND!", device.wait(Until.findObject(By.textContains("Location")), LAUNCH_TIMEOUT));
        // Finds the duration.
        assertNotNull("Duration NOT FOUND!", device.wait(Until.findObject(By.textContains("Duration")), LAUNCH_TIMEOUT));
        // Finds the "Apply Now" button
        assertNotNull("Can't find \"Apply Now\" button!", device.wait(Until.findObject(By.textContains("Apply Now")), LAUNCH_TIMEOUT));

    }

    @Test
    public void testViewButtonWorks() throws UiObjectNotFoundException {

        // Navigates to the page.
        UiObject emailInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/emailInputField"));
        emailInput.setText("email@email.com");

        UiObject passwordInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/passwordInputField"));
        passwordInput.setText("Password1!");

        UiObject2 loginBtn = device.wait(Until.findObject(By.text("Login")), LAUNCH_TIMEOUT);
        loginBtn.click();

        UiObject2 postJobBtn = device.wait(Until.findObject(By.text("Find a job")), LAUNCH_TIMEOUT);
        postJobBtn.click();

        UiObject2 recyclerCards = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "jobRecyclerView")), LAUNCH_TIMEOUT);
        UiObject2 firstCard = recyclerCards.getChildren().get(0);

        firstCard.click();

        UiObject2 viewOnMap = device.wait(Until.findObject(By.text("View on Map")), LAUNCH_TIMEOUT);
        String viewOnMapResId = viewOnMap.getResourceName();

        // // With this uncommented, the test passes.
        // // This implies the check for a new screen does work.
        // device.pressBack(); // Don't uncomment!

        // Ensures that the view is different before & after clicking "View on Map"
        assertNull("We can still see the \"View on Map\" button (likely didn't change activities!)",
                device.wait(Until.findObject(By.res(viewOnMapResId)), LAUNCH_TIMEOUT)
        );

    }

}
