package com.example.quickcash3130;

import static org.junit.Assert.assertNotNull;

import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import com.example.quickcash3130.initializer.UIAutomatorTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;

import org.junit.Test;

/**
 * test class tests the functionality of resetting password
 */
public class ResetPasswordUITest extends UIAutomatorTestInitializer {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);

    }

    /**
     * test checks if the password reset page can be successfully navigated to
     */
    @Test
    public void navigateToPasswordResetFormTest() {
        UiObject2 settingsBtn = device.wait(Until.findObject(By.text("Settings")), LAUNCH_TIMEOUT);
        assertNotNull("Settings button not found on login screen", settingsBtn);
        settingsBtn.click();
        UiObject2 resetPasswordBtn = device.wait(Until.findObject(By.text("Reset Password")), LAUNCH_TIMEOUT);
        assertNotNull("Reset Password button not found in Settings screen", resetPasswordBtn);
        resetPasswordBtn.click();
        UiObject2 emailField = device.wait(Until.findObject(By.res(LAUNCHER_PACKAGE, "resetPasswordEmail")), LAUNCH_TIMEOUT);
        assertNotNull("Email input field not found in ResetPassword screen", emailField);
        emailField.setText(FAKE_USER_EMAIL.getInner());
        UiObject2 submitButton = device.findObject(By.text("Submit"));
        assertNotNull("Submit button not found", submitButton);
        submitButton.click();
    }
}
