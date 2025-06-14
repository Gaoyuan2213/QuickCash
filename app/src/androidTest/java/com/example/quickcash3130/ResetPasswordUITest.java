package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;

public class ResetPasswordUITest {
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
    public void testNavigateToPasswordResetForm() throws UiObjectNotFoundException {
        UiObject emailInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/emailInputField"));
        emailInput.setText("shuto@shuto.com");
        UiObject passwordInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/passwordInputField"));
        passwordInput.setText("Password1*");
        UiObject loginBtn = device.findObject(new UiSelector().text("Login"));
        loginBtn.clickAndWaitForNewWindow();
        UiObject2 settingsBtn = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "settingsBtn")), LAUNCH_TIMEOUT);
        assertNotNull("Settings button not found on login screen", settingsBtn);
        settingsBtn.click();
        UiObject2 resetPasswordBtn = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "resetPasswordBtn")), LAUNCH_TIMEOUT);
        assertNotNull("Reset Password button not found in Settings screen", resetPasswordBtn);
        resetPasswordBtn.click();
        UiObject2 emailField = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "resetPasswordEmail")), LAUNCH_TIMEOUT);
        assertNotNull("Email input field not found in ResetPassword screen", emailField);
        emailField.setText("email@email.com");
        UiObject2 submitButton = device.findObject(By.res(LAUNCHER_PACKAGE, "registrationSubmitBtn"));
        assertNotNull("Submit button not found", submitButton);
        submitButton.click();
    }
}
