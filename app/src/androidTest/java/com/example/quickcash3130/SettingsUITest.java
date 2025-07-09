package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class SettingsUITest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private static final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;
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
                Role.EMPLOYEE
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

        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent intent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
    }

    @Test
    public void navigateSettingsTest() throws UiObjectNotFoundException {
        UiObject settingsBtn = device.findObject(new UiSelector().text("Settings"));
        settingsBtn.clickAndWaitForNewWindow();
        UiObject settingsPage = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/settingsPage"));
        assertTrue("Failed to navigate to settings page", settingsPage.exists());
    }

    @Test
    public void logoutRedirectTest() throws UiObjectNotFoundException {
        UiObject settingsBtn = device.findObject(new UiSelector().text("Settings"));
        settingsBtn.clickAndWaitForNewWindow();
        UiObject logoutBtn = device.findObject(new UiSelector().text("Log Out"));
        logoutBtn.click();
        UiObject confirmBtn = device.findObject(new UiSelector().text("Confirm"));
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(false);
        confirmBtn.clickAndWaitForNewWindow();
        UiObject loginPage = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/loginPage"));
        assertTrue("Failed to redirect to login page after logout", loginPage.exists());
    }

    @Test
    public void navigateResetPasswordTest() throws UiObjectNotFoundException {
        UiObject settingsBtn = device.findObject(new UiSelector().text("Settings"));
        settingsBtn.clickAndWaitForNewWindow();
        UiObject resetPasswordBtn = device.findObject(new UiSelector().text("Reset Password"));
        resetPasswordBtn.clickAndWaitForNewWindow();
        UiObject resetPasswordPage = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/resetPasswordPage"));
        assertTrue("Failed to navigate to settings page", resetPasswordPage.exists());
    }
}
