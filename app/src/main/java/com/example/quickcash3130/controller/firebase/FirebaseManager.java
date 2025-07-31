package com.example.quickcash3130.controller.firebase;

// Add these imports if they are not already there
import android.app.Application;

import com.example.quickcash3130.model.ApplicationStatus;
import com.example.quickcash3130.model.JobData;
import java.util.List;
import java.util.Map;

import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Password;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.model.userattribute.Username;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * class is a singleton-based class that encapsulates Firebase logic,
 *    and works with mocking so that tests can bypass access to the Firebase
 */
public class FirebaseManager {

    private static FirebaseManager instance; // the instance of the singleton

    private FirebaseManager() {
        // private constructor
    }

    /**
     * method gets the instance of the singleton, instantiating it if it does not yet exist
     * @return the instance of the singleton
     */
    public static FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    /**
     * method changes the instance from a valid instance to a mocked fake,
     *    used in testing to avoid needing to directly access the Firebase
     * @param mock the mock to set as the new instance
     */
    public static void setInstanceToMock(FirebaseManager mock) {
        instance = mock;
    }

    /**
     * method drops the instance to be null, for cleanup
     */
    public static void dropInstance() {
        instance = null;
    }


    /**
     * method registers a new account with the given email and password, if valid
     * @param email the email of the user
     * @param password the password of the user
     * @param username the username of the user
     * @param callback the callback that is called after the registration either succeeds or fails
     */
    public void register(
            Email email,
            Password password,
            Username username,
            Role role,
            RegisterManager.Callback callback // Assuming this callback is correctly defined in RegisterManager
    ) {

        RegisterManager.register(email, password, username, role, callback);
    }


    /**
     * method signs the user into their account if the email and password are valid
     * @param email the email of the user
     * @param password the password of the user
     * @param callback the callback which is called after the sign in either succeeds or fails
     */
    public void signIn(Email email, Password password, SignInManager.Callback callback) { // Assuming this callback is correctly defined in SignInManager
        SignInManager.signIn(email, password, callback);
    }


    /**
     * method signs the user out of their account
     */
    public void signOut() {
        FirebaseAuth.getInstance().signOut();
    }


    /**
     * method checks if the user is logged in to an account
     * @return true if the user is logged in
     */
    public boolean isLoggedIn() {
        return FirebaseAuth.getInstance().getUid() != null;
    }


    /**
     * method gets the ID of the user currently logged in
     * @return the ID of the user, as a string
     */
    public String getUserId() {
        return FirebaseAuth.getInstance().getUid();
    }


    /**
     * method gets the email of the user currently logged in
     * @return the email of the user, as a string
     */
    public String getUserEmail() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { return null; }
        return user.getEmail();
    }


    /**
     * Gets specified user and executes passed callback on the data.
     * @param callback The callback which is the function that will run on the supplied user data.
     */
    public void getUser(UserManager.Callback callback) { // Assuming this callback is correctly defined in UserManager
        UserManager.getUser(callback);
    }


    /**
     * method sets the role of the user currently logged in to the given role
     * @param role the role to set the user to
     * @param callback the callback that is called when either the set succeeds or fails
     */
    public void setUserRole(Role role, SetUserRoleManager.Callback callback) { // Assuming this callback is correctly defined in SetUserRoleManager
        SetUserRoleManager.setUserRole(role, callback);
    }


    /**
     * method sets the password of the user currently logged in to the new password
     * @param password the new password to change the user's password to
     * @param callback the callback that is called when the set either succeeds or fails
     */
    public void setPassword(Password password, SetPasswordManager.Callback callback) { // Assuming this callback is correctly defined in SetPasswordManager
        SetPasswordManager.setPassword(password, callback);
    }

    /**
     * method adds a new job posting to the Firebase
     * @param title the title for the job
     * @param description a description of the job
     * @param category the category of the job
     * @param duration the duration the job is offered
     * @param location the location at which the job is located, or null if not given
     * @param callback the callback that is called when the posting either succeeds or fails
     */
    public void postJob(
            String title,
            String description,
            String category,
            String duration,
            LocationData location,
            PostJobManager.Callback callback
    ) {

        PostJobManager.postJob(title, description, category, duration, location, callback);
    }


    /**
     * method finds all jobs from Firebase
     * @param callback the callback that is called after the jobs are successfully fetched, or fails
     */
    public void findJobs(FindJobsManager.Callback callback) { // Assuming this callback is correctly defined in FindJobsManager
        FindJobsManager.findJobs(callback);
    }


    /**
     * method adds an application for a job to the Firebase
     * @param jobId the ID of the job to apply to
     * @param message the message that is sent to the employer alongside the application
     * @param callback the callback that is called when application submission either succeeds or fails
     */
    public void applyForJob(String jobId, String message, ApplyForJobManager.Callback callback) { // Assuming this callback is correctly defined in ApplyForJobManager
        ApplyForJobManager.applyForJob(jobId, message, callback);
    }


    /**
     * method gets all job applications that the user has applied for, if they are an employee
     * @param callback the callback that is called when the fetch either succeeds or fails
     */
    public void getEmployeeJobApplications(JobApplicationsManager.GetCallback callback) { // Assuming this callback is correctly defined in JobApplicationsManager
        JobApplicationsManager.getEmployeeJobApplications(callback);
    }

    /**
     * method favourites a job to the Firebase
     * @param jobId the ID of the job to favourite
     * @param callback the callback that is called when favourite either succeeds or fails
     */
    public void addFavourite(String jobId, UserFavouritesManager.SetCallback callback) {
        getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                UserFavouritesManager.addFavourite(user.getId(), jobId, callback);
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });
    }

    /**
     * method remove favourite from the Firebase
     * @param jobId the ID of the job to favourite
     * @param callback the callback that is called when remove either succeeds or fails
     */
    public void removeFavourite(String jobId, UserFavouritesManager.SetCallback callback) {
        getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                UserFavouritesManager.removeFavourite(user.getId(), jobId, callback);
            }

            @Override
            public void reject(Exception e) {
                callback.reject(e);
            }
        });
    }

    /**
     * method gets all job that the user favourited, if they are an employee
     * @param callback the callback that is called when the fetch either succeeds or fails
     */
    public void getEmployeeFavouritedJobs(UserFavouritesManager.GetCallback callback) {
        UserFavouritesManager.getEmployeeFavouritedJobs(callback);
    }



    /**
     * method gets all job applications for the given job
     * @param jobId the ID of the job to fetch the applications for
     * @param callback the callback that is called when the fetch either succeeds or fails
     */
    public void getJobJobApplications(String jobId, JobApplicationsManager.GetCallback callback) { // Assuming this callback is correctly defined in JobApplicationsManager
        JobApplicationsManager.getJobJobApplications(jobId, callback);
    }


    /**
     * method sets the status of the given application to the given status
     * @param applicationId the ID of the application to update
     * @param status the new status of the application
     * @param callback the callback that is called when the set either succeeds or fails
     */
    public void setApplicationStatus(String applicationId, ApplicationStatus status, JobApplicationsManager.SetCallback callback) { // Assuming this callback is correctly defined in JobApplicationsManager
        JobApplicationsManager.setApplicationStatus(applicationId, status, callback);
    }



    /**
     * Fetches jobs for the current employer.
     * This method is an instance method in FirebaseManager that delegates
     * to the static method in EditJobManager.
     *
     * @param callback The callback to be invoked with the result.
     *                 This should be of type EditJobManager.FetchJobsCallback.
     */
    public void getJobsForCurrentEmployer(EditJobManager.FetchJobsCallback callback) {
        EditJobManager.getJobsForCurrentEmployer(callback);
    }

    /**
     * Fetches details for a specific job.
     * This method is an instance method in FirebaseManager that delegates
     * to the static method in EditJobManager.
     *
     * @param jobIdToFetch The ID of the job to fetch.
     * @param callback     The callback to be invoked with the result.
     *                     This should be of type EditJobManager.FetchJobDetailsCallback.
     */
    public void getJobDetails(String jobIdToFetch, EditJobManager.FetchJobDetailsCallback callback) {
        EditJobManager.getJobDetails(jobIdToFetch, callback);
    }

    /**
     * Updates an existing job.
     * This method is an instance method in FirebaseManager that delegates
     * to the static method in EditJobManager.
     *
     * @param jobIdToUpdate        The ID of the job to update.
     * @param updatedJobDataMap    A map containing the fields to update and their new values.
     * @param originalEmployerId   The ID of the employer who originally posted the job (for authorization).
     * @param callback             The callback to be invoked upon completion.
     *                             This should be of type EditJobManager.UpdateJobCallback.
     */
    public void updateJob(String jobIdToUpdate, Map<String, Object> updatedJobDataMap, String originalEmployerId, EditJobManager.UpdateJobCallback callback) {
        EditJobManager.updateJob(jobIdToUpdate, updatedJobDataMap, originalEmployerId, callback);
    }

}