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

import com.example.quickcash3130.Core.User;
import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Role;
import com.example.quickcash3130.Core.UserAttributes.RoleList;
import com.example.quickcash3130.Core.UserAttributes.Username;
import com.example.quickcash3130.controller.FirebaseManager;
import com.example.quickcash3130.controller.UserManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class ResetPasswordUITest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;
    private FirebaseManager mockFirebaseManager;

    @Before
    public void setup() {
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);
        doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(new User(
                    "",
                    Username.fromString("Test").unwrap(),
                    Email.fromString("test@test.com").unwrap(),
                    RoleList.fromRole(Role.EMPLOYEE))
            );
            return null;
        }).when(mockFirebaseManager).getUser(any());
        Mockito.when(mockFirebaseManager.getUserEmail()).thenReturn("test@test.com");
        FirebaseManager.setInstanceToMock(mockFirebaseManager);

        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent appIntent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        context.startActivity(appIntent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @After
    public void tearDown() {
        FirebaseManager.resetInstance();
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
