package com.example.quickcash3130;


import org.junit.Test;
import static org.junit.Assert.*;

public class LoginValidatorTest {

    @Test
    public void validEmail_returnsTrue() {
        assertNull(Registration.isValidEmail("test@example.com"));
    }

    @Test
    public void invalidEmail_returnsError() {
        assertNotNull(Registration.isValidEmail("test@wrong"));
    }

    @Test
    public void validPassword_returnsTrue() {
        assertTrue(Registration.isValidPassword("Valid123!"));
    }

    @Test
    public void invalidPassword_returnsFalse() {
        assertFalse(Registration.isValidPassword("bad"));
    }

    @Test
    public void validUsername_returnsNull() {
        assertNull(Registration.isValidUsername("Zeph123"));
    }

    @Test
    public void invalidUsername_tooShort_returnsError() {
        assertNotNull(Registration.isValidUsername("Z1"));
    }

    @Test
    public void invalidUsername_hasSpecialChar_returnsError() {
        assertNotNull(Registration.isValidUsername("Zeph@123"));
    }
}
