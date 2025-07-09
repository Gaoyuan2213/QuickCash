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
import com.example.quickcash3130.controller.firebase.SetUserRoleManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class DashboardUITest {
    private static final String LAUNCHER_PACKAGE = "com.example.quickcash3130";
    private UiDevice device;
    private FirebaseManager mockFirebaseManager;
    private LocationPermissionManager mockLocationPermissionManager;
    private static final int LAUNCH_TIMEOUT = 5000;

    @Before
    public void setup(){
        UserData user = new UserData(
            "",
            Username.fromString("Test").unwrap(),
            Email.fromString("test@test.com").unwrap(),
            Role.EMPLOYEE
        );
        mockFirebaseManager = Mockito.mock(FirebaseManager.class);
        Mockito.when(mockFirebaseManager.isLoggedIn()).thenReturn(true);

        Mockito.doAnswer(invocation -> {
            UserManager.Callback callback = invocation.getArgument(0);
            callback.resolve(user);
            return null;
        }).when(mockFirebaseManager).getUser(any());

        Mockito.doAnswer(invocation -> {
            Role role = invocation.getArgument(0);
            SetUserRoleManager.Callback callback = invocation.getArgument(1);
            callback.resolve();
            user.setRole(role);
            return null;
        }).when(mockFirebaseManager).setUserRole(any(), any());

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
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(LAUNCHER_PACKAGE);
        assert launchIntent != null;
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launchIntent);
        device.wait(Until.hasObject(By.pkg(LAUNCHER_PACKAGE).depth(0)), LAUNCH_TIMEOUT);
    }

    @After
    public void tearDown() {
        FirebaseManager.dropInstance();
        LocationPermissionManager.dropInstance();
    }

    @Test
    public void checkIfMovedBackFromSettingsActivity() throws UiObjectNotFoundException {
        UiObject setting = device.findObject(new UiSelector().text("Settings"));
        setting.click();
        UiObject switchRoleBtn = device.findObject(new UiSelector().text("Switch Role"));
        switchRoleBtn.click();
        UiObject emailValidateText = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/emailConfirmEditText"));
        emailValidateText.setText("test@test.com");
        UiObject emailValidateConfirmBtn = device.findObject(new UiSelector().text("Confirm"));
        emailValidateConfirmBtn.click();
        assertTrue("Did not move back to dashboard", device.findObject(new UiSelector().textContains("Welcome")).exists());
    }

    @Test
    public void checkIfUsernameShows() throws UiObjectNotFoundException {
        UiObject welTextview = device.findObject(new UiSelector().textContains("Welcome"));
        String actualText = welTextview.getText();
        assertTrue("Username is not shown on dashboard", actualText.contains("Test"));
    }

    @Test
    public void checkIfRoleUpdated() throws UiObjectNotFoundException {
        UiObject setting = device.findObject(new UiSelector().text("Settings"));
        setting.click();
        UiObject switchRoleBtn = device.findObject(new UiSelector().text("Switch Role"));
        switchRoleBtn.click();
        UiObject emailValidateText = device.findObject(new UiSelector().resourceId(LAUNCHER_PACKAGE + ":id/emailConfirmEditText"));
        emailValidateText.setText("test@test.com");
        UiObject emailValidateConfirmBtn = device.findObject(new UiSelector().text("Confirm"));
        emailValidateConfirmBtn.click();
        UiObject roleLabel = device.findObject(new UiSelector().textContains("Your role is: "));
        assertTrue("Role not changed to employer", roleLabel.getText().contains("EMPLOYER"));

        setting.click();
        switchRoleBtn.click();
        emailValidateText.setText("test@test.com");
        emailValidateConfirmBtn.click();
        assertTrue("Role not changed to employee", roleLabel.getText().contains("EMPLOYEE"));
    }
}
