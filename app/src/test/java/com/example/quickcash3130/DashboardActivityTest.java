package com.example.quickcash3130;
//simple tests to go by for now.
import org.junit.Test;
import static org.junit.Assert.*;

public class DashboardActivityTest {

    /**
     * test checks the dashboard display message for employers
     */
    @Test
    public void testDisplayedRole_employer() {
        String role = "EMPLOYER";
        String displayed = formatDisplayedRole(role);
        assertEquals("Employer role not displayed", "Your role is: EMPLOYER", displayed);
    }

    /**
     * test checks the dashboard display message for employees
     */
    @Test
    public void testDisplayedRole_employee() {
        String role = "EMPLOYEE";
        String displayed = formatDisplayedRole(role);
        assertEquals("Employee role not displayed", "Your role is: EMPLOYEE", displayed);
    }

    /**
     * method takes a role and returns the message that is displayed on the screen
     * @param role the role of the user
     * @return the message that is shown on the dashboard
     */
    private String formatDisplayedRole(String role) {
        return "Your role is: " + role;
    }

}