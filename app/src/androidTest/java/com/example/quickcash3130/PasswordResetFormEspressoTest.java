package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.PasswordResetForm;

import org.junit.Test;


/**
 * test class tests the contents of the password reset form page
 */
public class PasswordResetFormEspressoTest extends EspressoTestInitializer<PasswordResetForm> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
    }

    @Override
    protected ActivityScenario<PasswordResetForm> getScenario() {
        return ActivityScenario.launch(PasswordResetForm.class);
    }


    /**
     * test checks if all the interactable elements of the page are correctly accessible
     */
    @Test
    public void validNewPasswordTest() {
        Espresso.onView(withId(R.id.editTextTextPassword)).perform(typeText("Password123!"));
        Espresso.onView(withId(R.id.editTextTextPassword3)).perform(typeText("Password123!"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.passwordConfirmButton)).perform(click());
    }

    /**
     * test checks if the password confirm button exists
     */
    @Test
    public void clickSubmitButtonTest() {
        Espresso.onView(withId(R.id.passwordConfirmButton)).perform(click());
    }
}
