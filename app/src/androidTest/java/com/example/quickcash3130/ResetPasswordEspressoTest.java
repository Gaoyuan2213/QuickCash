package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;

import com.example.quickcash3130.initializer.EspressoTestInitializer;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.view.ResetPassword;

import org.junit.Test;


public class ResetPasswordEspressoTest extends EspressoTestInitializer<ResetPassword> {

    @Override
    protected void defineMocks() {
        defineLoggedIn(Role.EMPLOYEE);
    }

    @Override
    protected ActivityScenario<ResetPassword> getScenario() {
        return ActivityScenario.launch(ResetPassword.class);
    }


    @Test
    public void checkValidEmailTest() {
        Espresso.onView(withId(R.id.resetPasswordEmail)).perform(typeText("garfieldthecat@email.com"));
        Espresso.closeSoftKeyboard();
        Espresso.onView(withId(R.id.registrationSubmitBtn)).perform(click());
    }
}