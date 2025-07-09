package com.example.quickcash3130;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;

import com.example.quickcash3130.controller.firebase.SetUserRoleManager;
import com.example.quickcash3130.initializer.UIAutomatorTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * test class tests dashboard functionality not specific to employees or employers
 */
public class DashboardUITest extends UIAutomatorTestInitializer {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);

        Mockito.doAnswer(invocation -> {
            Role role = invocation.getArgument(0);
            SetUserRoleManager.Callback callback = invocation.getArgument(1);
            callback.resolve();
            defineLoggedIn(role);
            return null;
        }).when(mockFirebaseManager).setUserRole(any(), any());
    }

    /**
     * test checks if switching roles correctly redirects back to the dashboard
     * @throws UiObjectNotFoundException if the elements are not found
     */
    @Test
    public void checkIfMovedBackFromSettingsActivityTest() throws UiObjectNotFoundException {
        UiObject setting = device.findObject(new UiSelector().text("Settings"));
        setting.click();
        UiObject switchRoleBtn = device.findObject(new UiSelector().text("Switch Role"));
        switchRoleBtn.click();
        UiObject emailValidateText = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/emailConfirmEditText"));
        emailValidateText.setText(FAKE_USER_EMAIL.getInner());
        UiObject emailValidateConfirmBtn = device.findObject(new UiSelector().text("Confirm"));
        emailValidateConfirmBtn.click();
        assertTrue("Did not move back to dashboard", device.findObject(new UiSelector().textContains("Welcome")).exists());
    }

    /**
     * test checks if the username is shown on the dashboard
     * @throws UiObjectNotFoundException if the elements are not found
     */
    @Test
    public void usernameShowsTest() throws UiObjectNotFoundException {
        UiObject welTextview = device.findObject(new UiSelector().textContains("Welcome"));
        String actualText = welTextview.getText();
        assertTrue("Username is not shown on dashboard", actualText.contains(FAKE_USER_NAME.getInner()));
    }

    /**
     * test checks if the role switching correctly changes the role shown on the dashboard
     * @throws UiObjectNotFoundException if the elements are not found
     */
    @Test
    public void roleUpdatedFromEmployeeTest() throws UiObjectNotFoundException {
        UiObject setting = device.findObject(new UiSelector().text("Settings"));
        setting.click();
        UiObject switchRoleBtn = device.findObject(new UiSelector().text("Switch Role"));
        switchRoleBtn.click();
        UiObject emailValidateText = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/emailConfirmEditText"));
        emailValidateText.setText(FAKE_USER_EMAIL.getInner());
        UiObject emailValidateConfirmBtn = device.findObject(new UiSelector().text("Confirm"));
        emailValidateConfirmBtn.click();
        UiObject roleLabel = device.findObject(new UiSelector().textContains("Your role is: "));
        assertTrue("Role not changed to employer", roleLabel.getText().contains("EMPLOYER"));

        setting.click();
        switchRoleBtn.click();
        emailValidateText.setText(FAKE_USER_EMAIL.getInner());
        emailValidateConfirmBtn.click();
        assertTrue("Role not changed to employee", roleLabel.getText().contains("EMPLOYEE"));
    }
}
