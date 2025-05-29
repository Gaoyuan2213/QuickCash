package com.example.quickcash3130;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Rule;
import org.junit.Test;


public class ResetPasswordEspressoTest {
    @Rule
    public ActivityScenarioRule<ResetPassword> settingsActivityScenarioRule =
            new ActivityScenarioRule<>(ResetPassword.class);


}
