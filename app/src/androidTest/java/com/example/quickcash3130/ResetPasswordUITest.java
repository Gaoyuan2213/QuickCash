package com.example.quickcash3130;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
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

public class ResetPasswordUITest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private static final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;
    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;

    @Before
    public void setup() {
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(new UserData(
                "",
                Username.fromString("Test").unwrap(),
                Email.fromString("test@test.com").unwrap(),
                Role.EMPLOYEE
            ));
            return null;
        }).when(mockFirebaseManager).getUser(any());
        Mockito.when(mockFirebaseManager.getUserEmail()).thenReturn("test@test.com");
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
        final Intent appIntent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        context.startActivity(appIntent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
    }

    @Test
    public void testNavigateToPasswordResetForm() {
        UiObject2 settingsBtn = device.wait(Until.findObject(By.text("Settings")), LAUNCH_TIMEOUT);
        assertNotNull("Settings button not found on login screen", settingsBtn);
        settingsBtn.click();
        UiObject2 resetPasswordBtn = device.wait(Until.findObject(By.text("Reset Password")), LAUNCH_TIMEOUT);
        assertNotNull("Reset Password button not found in Settings screen", resetPasswordBtn);
        resetPasswordBtn.click();
        UiObject2 emailField = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "resetPasswordEmail")), LAUNCH_TIMEOUT);
        assertNotNull("Email input field not found in ResetPassword screen", emailField);
        emailField.setText("test@test.com");
        UiObject2 submitButton = device.findObject(By.text("Submit"));
        assertNotNull("Submit button not found", submitButton);
        submitButton.click();
    }
}
