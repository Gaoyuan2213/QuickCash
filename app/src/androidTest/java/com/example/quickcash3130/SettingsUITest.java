package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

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

public class SettingsUITest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent intent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void navigateSettingsTest() throws UiObjectNotFoundException {
        UiObject emailInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/usernameInputField"));
        emailInput.setText("shuto@shuto.com");
        UiObject passwordInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/passwordInputField"));
        passwordInput.setText("Password1*");
        UiObject loginBtn = device.findObject(new UiSelector().text("Login"));
        loginBtn.clickAndWaitForNewWindow();
        UiObject settingsBtn = device.findObject(new UiSelector().text("Settings"));
        settingsBtn.clickAndWaitForNewWindow();
        UiObject label = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/settingsPage"));
        assertTrue("Failed to navigate to settings page", label.exists());
    }

    @Test
    public void logoutRedirectTest() throws UiObjectNotFoundException {
        UiObject emailInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/usernameInputField"));
        emailInput.setText("shuto@shuto.com");
        UiObject passwordInput = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/passwordInputField"));
        passwordInput.setText("Password1*");
        UiObject loginBtn = device.findObject(new UiSelector().text("Login"));
        loginBtn.clickAndWaitForNewWindow();
        UiObject settingsBtn = device.findObject(new UiSelector().text("Settings"));
        settingsBtn.clickAndWaitForNewWindow();
        UiObject logoutBtn = device.findObject(new UiSelector().text("Log Out"));
        logoutBtn.click();
        UiObject confirmBtn = device.findObject(new UiSelector().text("Confirm"));
        confirmBtn.clickAndWaitForNewWindow();
        UiObject label = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/loginPage"));
        assertTrue("Failed to redirect to login page after logout", label.exists());
    }

    @Test
    public void navigateResetPasswordTest() {
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.resetPasswordBtn)).perform(click());
        UiObject2 label = device.findObject(By.res(LAUNCHER_PACKAGE, "resetPasswordPage"));
    }
}
