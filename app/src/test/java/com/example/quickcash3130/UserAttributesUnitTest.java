package com.example.quickcash3130;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.example.quickcash3130.Core.UserAttributes.*;

public class UserAttributesUnitTest {

    /**
     * Test for checking email validation.
     * @see Email
     */
    @Test
    public void test_email_validation() {

        // Valid Emails
        assertTrue("Email should be valid", Email.fromString("email@email.email").isOk());
        assertTrue("Email should be valid", Email.fromString("computer@science.fbi").isOk());
        assertTrue("Email should be valid", Email.fromString("woah.some-really_weirdEMAIL@d0ma-n.gov").isOk()); // Should still be valid.

        // // This is just stress testing.
        // // This shouldn't be expected to work in the future.
        // String just_barely_an_email = "bru!#!#!$+#$_+h/+*@email123123.comm--";
        // assertNull(Email.from_string(just_barely_an_email).isOk());

        // InValid Emails
        assertFalse("Email should be invalid", Email.fromString("bruh").isOk());
        assertFalse("Email should be invalid", Email.fromString("").isOk());
        assertFalse("Email should be invalid", Email.fromString("@gmail.com").isOk());
        // assertFalse(Email.from_string("tld@com").isOk()); // Should be fixed (maybe)? (currently is allowed).
    }

    /**
     * Test for checking username validation.
     * @see Username
     */
    @Test
    public void test_username_validation() {

        // // We may want to modify the logic for username validation.
        // // While "special characters" aren't allowed, most utf-8 characters are.
        // // This seems a little inconsistent.
        // // The following is an example of this:
        // assertFalse(   Username.from_string("\u2728GothGirl\u2661").isOk()); // "✨GothGirl♡" is valid.
        // assertTrue(Username.from_string("mark_tobin").isOk());           // "mark_tobin" is invalid.

        // Valid usernames
        assertTrue("Username should be valid", Username.fromString("some1and2").isOk());
        assertTrue("Username should be valid", Username.fromString("markiscool").isOk());
        assertTrue("Username should be valid", Username.fromString("borgur").isOk());
        assertTrue("Username should be valid", Username.fromString("teapot").isOk());

        // Invalid usernames
        assertFalse("Username should be invalid", Username.fromString("").isOk()); // Empty
        assertFalse("Username should be invalid", Username.fromString("!@#$%^&*()_").isOk()); // Exclusively Special Characters
        assertFalse("Username should be invalid", Username.fromString("b").isOk()); // Too Short
        assertFalse("Username should be invalid", Username.fromString("1234567891011").isOk()); // Too Long
        assertFalse("Username should be invalid", Username.fromString("to_school-fo-cool\"").isOk());
        assertFalse("Username should be invalid", Username.fromString("Robert'); DROP TABLE Students; --").isOk());
    }

    /**
     * Test for checking password validation.
     * @see Password
     */
    @Test
    public void test_password_validation() {

        // Valid Passwords.
        assertTrue("Password should be valid", Password.fromString("Password1!").isOk());

        // Invalid Passwords.
        assertFalse("Password should be invalid", Password.fromString("").isOk());
        assertFalse("Password should be invalid", Password.fromString("PASSWORD").isOk());
        assertFalse("Password should be invalid", Password.fromString("password").isOk());
        assertFalse("Password should be invalid", Password.fromString("00000000").isOk());
        assertFalse("Password should be invalid", Password.fromString("!!!!!!!!").isOk());
    }
}