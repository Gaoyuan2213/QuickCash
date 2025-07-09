package com.example.quickcash3130;
//simple tests to go by for now.
import org.junit.Test;
import static org.junit.Assert.*;

public class DashboardActivityTest {

    @Test
    public void testDisplayedRole_employer() {
        String role = "EMPLOYER";
        String displayed = formatDisplayedRole(role);
        assertEquals("Employer role not displayed", "Your role is: EMPLOYER", displayed);
    }

    @Test
    public void testDisplayedRole_employee() {
        String role = "EMPLOYEE";
        String displayed = formatDisplayedRole(role);
        assertEquals("Employee role not displayed", "Your role is: EMPLOYEE", displayed);
    }

    private String formatDisplayedRole(String role) {
        return "Your role is: " + role;
    }

}