package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.junit.Before;
import org.junit.Test;

public class DashboardUIAutomatorTest {
    final String launcherPackage = "com.example.quickcash3130";
    private UiDevice device;
    private static final int LAUNCH_TIMEOUT = 5000;

    @Before
    public void setup(){
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        assert launchIntent != null;
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launchIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

    }

    @Test
    public void checkIfMovedBackFromSettingsActivity() throws UiObjectNotFoundException {
        UiObject email =  device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/emailInputField"));
        email.setText("gaoyuan@dal.ca");
        UiObject password = device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/passwordInputField"));
        password.setText("Zhgy2023@");
        UiObject login = device.findObject(new UiSelector().text("Login"));

        login.click();
        UiObject setting = device.findObject(new UiSelector().text("Settings"));
        setting.click();
        UiObject spinner = device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/Select_role"));
        spinner.click();
        UiObject employeeOption = device.findObject(new UiSelector().text("EMPLOYEE"));
        employeeOption.click();
        assertTrue(device.findObject(new UiSelector().textContains("Welcome")).exists());
    }

    @Test
    public void checkIfUsernameShows() throws UiObjectNotFoundException {
        UiObject email =  device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/emailInputField"));
        email.setText("gaoyuan@dal.ca");
        UiObject password = device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/passwordInputField"));
        password.setText("Zhgy2023@");
        UiObject login = device.findObject(new UiSelector().text("Login"));

        login.click();
        UiObject welTextview = device.findObject(new UiSelector().textContains("Welcome"));
        String actualText = welTextview.getText();
        assertTrue(actualText.contains("gaoyuan"));
    }

    @Test
    public void checkIfRoleUpdated() throws UiObjectNotFoundException, InterruptedException {
        UiObject email =  device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/emailInputField"));
        email.setText("gaoyuan@dal.ca");
        UiObject password = device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/passwordInputField"));
        password.setText("Zhgy2023@");
        UiObject login = device.findObject(new UiSelector().text("Login"));
        login.click();
        UiObject setting = device.findObject(new UiSelector().text("Settings"));
        setting.click();
        UiObject spinner = device.findObject(new UiSelector().resourceId("com.example.quickcash3130:id/Select_role"));
        spinner.click();
        UiObject employeeOption = device.findObject(new UiSelector().text("EMPLOYEE"));
        employeeOption.click();
        Thread.sleep(1000);
        setting.click();
        spinner.click();
        UiObject employerOption = device.findObject(new UiSelector().text("EMPLOYER"));
        employerOption.click();
        Thread.sleep(1000);
        String userid = "p3d0UECGq8MbHXWp99zRM0meoBZ2";
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(userid)
                .child("roles")
                .child("0");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String role = snapshot.getValue(String.class);
                assertEquals("EMPLOYER",role);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
