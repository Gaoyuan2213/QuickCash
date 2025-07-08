package com.example.quickcash3130.initializer;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import org.junit.Before;

/**
 * helper class initializes a basic UI Automator test, intended to be inherited
 */
public abstract class UIAutomatorTestInitializer extends ApplicationTestInitializer {
    protected static final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    protected static final int LAUNCH_TIMEOUT = 5000;

    protected UiDevice device;


    @Before
    public void setupDevice() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        assert launchIntent != null;
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launchIntent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }
}
