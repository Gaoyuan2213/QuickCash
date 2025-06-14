package com.example.quickcash3130;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertEquals;

import androidx.test.core.app.ApplicationProvider;


import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.example.quickcash3130.Core.UserAttributes.Role;

import org.junit.Before;
import org.junit.Test;

public class DashboardActivityTest {
    private static final int LAUNCH_TIMEOUT = 5000;

    private UiDevice device;
    private DashboardActivity activity;
    @Before
    public void setup(){
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent appIntent = new Intent(context, DashboardActivity.class);

        appIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        appIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity = (DashboardActivity) InstrumentationRegistry.getInstrumentation().startActivitySync(appIntent);


    }
    @Test
    public void uiHideEmployee(){
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {

            activity.updateInterface(Role.EMPLOYER.toString());
            View Employeebtn = activity.findViewById(R.id.find);
            assertEquals(View.GONE, Employeebtn.getVisibility());

        });
    }
    @Test
    public void uiHideEmployer(){
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            activity.updateInterface(Role.EMPLOYEE.toString());
            View Employerbtn = activity.findViewById(R.id.post);
            assertEquals(View.GONE,Employerbtn.getVisibility());
        });
    }
}