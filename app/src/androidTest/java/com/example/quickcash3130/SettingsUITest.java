package com.example.quickcash3130;

import static org.junit.Assert.assertTrue;

import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;

import com.example.quickcash3130.initializer.UIAutomatorTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;

import org.junit.Test;

/**
 * test class tests the setting page functionality
 */
public class SettingsUITest extends UIAutomatorTestInitializer {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
    }

    @Test
    public void navigateSettingsTest() throws UiObjectNotFoundException {
        UiObject settingsBtn = device.findObject(new UiSelector().text("Settings"));
        settingsBtn.clickAndWaitForNewWindow();
        UiObject settingsPage = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/settingsPage"));
        assertTrue("Failed to navigate to settings page", settingsPage.exists());
    }

    /**
     * test checks if logging out redirects to the dashboard
     * @throws UiObjectNotFoundException if the elements are not found
     */
    @Test
    public void logoutRedirectTest() throws UiObjectNotFoundException {
        UiObject settingsBtn = device.findObject(new UiSelector().text("Settings"));
        settingsBtn.clickAndWaitForNewWindow();
        UiObject logoutBtn = device.findObject(new UiSelector().text("Log Out"));
        logoutBtn.click();
        UiObject confirmBtn = device.findObject(new UiSelector().text("Confirm"));
        defineLoggedOut();
        confirmBtn.clickAndWaitForNewWindow();
        UiObject loginPage = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/loginPage"));
        assertTrue("Failed to redirect to login page after logout", loginPage.exists());
    }

    /**
     * test checks if clicking on the reset password button redirects to the reset password page
     * @throws UiObjectNotFoundException if the elements are not found
     */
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
