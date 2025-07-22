package com.example.quickcash3130.controller.notification;

/**
 * manager class handles logic to send and listen to notifications
 * it uses a singleton system, in order to work with mocking for tests
 */
public class AppNotificationManager {
    private static AppNotificationManager instance;


    private AppNotificationManager() {
        // private constructor
    }

    /**
     * method gets the singleton instance, creating a new one if not already instantiated
     * @return the instance of the singleton
     */
    public AppNotificationManager getInstance() {
        if (instance == null) {
            instance = new AppNotificationManager();
        }
        return instance;
    }

    /**
     * method changes the instance from a valid instance to a mocked fake,
     *    used in testing to avoid needing to directly access the notifications
     * @param mock the mock to set as the new instance
     */
    public static void setInstanceToMock(AppNotificationManager mock) {
        instance = mock;
    }

    /**
     * method drops the instance to be null, for cleanup
     */
    public static void dropInstance() {
        instance = null;
    }


    /**
     * method sends a notification to all listening devices
     */
    public void sendNotification() {

    }


    /**
     * method listens for any notifications, informing the user if it is for a nearby job
     */
    public void listenForNotification() {

    }
}
