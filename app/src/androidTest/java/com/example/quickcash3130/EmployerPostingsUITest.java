package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;

public class EmployerPostingsUITest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent intent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfEmployerCanViewPostedJobs() throws UiObjectNotFoundException {
        UiObject email = device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/emailInputField"));
        email.setText("kevin@email.com");
        UiObject password = device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/passwordInputField"));
        password.setText("Password1!");
        UiObject login = device.findObject(new UiSelector().text("Login"));
        login.click();
        UiObject myJobs = device.findObject(new UiSelector().text("My Jobs"));
        myJobs.click();
        assertTrue(device.findObject(new UiSelector().textContains("My Postings")).exists());
        UiObject postedJob = device.findObject(new UiSelector().text("test job"));
        postedJob.click();
        UiObject applicantEntry = device.findObject(new UiSelector().textContains("Applicant Name"));
        assertTrue(applicantEntry.exists());
    }
}
