package com.example.quickcash3130.initializer;

import android.app.Activity;

import androidx.test.core.app.ActivityScenario;

import org.junit.After;
import org.junit.Before;

/**
 * helper class initializes a basic Espresso test, intended to be inherited
 * @param <T> the activity to test
 */
public abstract class EspressoTestInitializer<T extends Activity> extends ApplicationTestInitializer {
    protected ActivityScenario<T> scenario;

    @Before
    public final void setupScenario() {
        scenario = getScenario();
        scenario.onActivity(activity -> { });
    }

    @After
    public final void tearDownScenario() {
        scenario.close();
    }

    /**
     * method is intended to return an instance of the scenario
     * it is odd that this method is needed, but since T.class is invalid this is the best option
     * @return an instance of the scenario
     */
    protected abstract ActivityScenario<T> getScenario();
}
