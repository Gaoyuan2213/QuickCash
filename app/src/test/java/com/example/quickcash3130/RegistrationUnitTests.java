package com.example.quickcash3130;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RegistrationUnitTests {

    /**
     * Test for checking email validation.
     * @see Registration#isValidEmail(String)
     */
    @Test
    public void test_email_validation() {

        // Valid Emails
        assertNull(Registration.isValidEmail("email@email.email"));
        assertNull(Registration.isValidEmail("computer@science.fbi"));
        assertNull(Registration.isValidEmail("woah.some-really_weirdEMAIL@d0ma-n.gov")); // Should still be valid.

        // // This is just stress testing.
        // // This shouldn't be expected to work in the future.
        // String just_barely_an_email = "bru!#!#!$+#$_+h/+*@email123123.comm--";
        // assertNull(Registration.isValidEmail(just_barely_an_email));

        // InValid Emails
        assertNotNull(Registration.isValidEmail("bruh"));
        assertNotNull(Registration.isValidEmail(""));
        assertNotNull(Registration.isValidEmail("@gmail.com"));
        // assertNotNull(Registration.isValidEmail("tld@com")); // Should be fixed (maybe)? (currently is allowed).

    }

    /**
     * Test for checking username validation.
     * @see Registration#isValidUsername(String)
     */
    @Test
    public void test_username_validation() {

        // // We may want to modify the logic for username validation.
        // // While "special characters" aren't allowed, most utf-8 characters are.
        // // This seems a little inconsistent.
        // // The following is an example of this:
        // assertNull(   Registration.isValidUsername("\u2728GothGirl\u2661")); // "✨GothGirl♡" is valid.
        // assertNotNull(Registration.isValidUsername("mark_tobin"));           // "mark_tobin" is invalid.

        // Valid usernames
        assertNull(Registration.isValidUsername("some1and2"));
        assertNull(Registration.isValidUsername("markiscool"));
        assertNull(Registration.isValidUsername("borgur"));
        assertNull(Registration.isValidUsername("teapot"));

        // Invalid usernames
        assertNotNull(Registration.isValidUsername("")); // Empty
        assertNotNull(Registration.isValidUsername("!@#$%^&*()_")); // Exclusively Special Characters
        assertNotNull(Registration.isValidUsername("b")); // Too Short
        assertNotNull(Registration.isValidUsername("1234567891011")); // Too Long
        assertNotNull(Registration.isValidUsername("to_school-fo-cool\""));
        assertNotNull(Registration.isValidUsername("Robert'); DROP TABLE Students; --"));

    }

    /**
     * Test for checking password validation.
     * @see Registration#isValidPassword(String)
     */
    @Test
    public void test_password_validation() {

        // Valid Passwords.
        assertTrue(Registration.isValidPassword("Password1!"));

        // Invalid Passwords.
        assertFalse(Registration.isValidPassword(""));
        assertFalse(Registration.isValidPassword("PASSWORD"));
        assertFalse(Registration.isValidPassword("password"));
        assertFalse(Registration.isValidPassword("00000000"));
        assertFalse(Registration.isValidPassword("!!!!!!!!"));

    }

}