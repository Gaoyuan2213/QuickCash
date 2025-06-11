package com.example.quickcash3130;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.example.quickcash3130.core.user_attributes.*;

public class UserAttributesUnitTest {

    /**
     * Test for checking email validation.
     * @see Email
     */
    @Test
    public void test_email_validation() {

        // Valid Emails
        assertTrue(Email.from_string("email@email.email").isOk());
        assertTrue(Email.from_string("computer@science.fbi").isOk());
        assertTrue(Email.from_string("woah.some-really_weirdEMAIL@d0ma-n.gov").isOk()); // Should still be valid.

        // // This is just stress testing.
        // // This shouldn't be expected to work in the future.
        // String just_barely_an_email = "bru!#!#!$+#$_+h/+*@email123123.comm--";
        // assertNull(Email.from_string(just_barely_an_email).isOk());

        // InValid Emails
        assertFalse(Email.from_string("bruh").isOk());
        assertFalse(Email.from_string("").isOk());
        assertFalse(Email.from_string("@gmail.com").isOk());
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
        assertTrue(Username.from_string("some1and2").isOk());
        assertTrue(Username.from_string("markiscool").isOk());
        assertTrue(Username.from_string("borgur").isOk());
        assertTrue(Username.from_string("teapot").isOk());

        // Invalid usernames
        assertFalse(Username.from_string("").isOk()); // Empty
        assertFalse(Username.from_string("!@#$%^&*()_").isOk()); // Exclusively Special Characters
        assertFalse(Username.from_string("b").isOk()); // Too Short
        assertFalse(Username.from_string("1234567891011").isOk()); // Too Long
        assertFalse(Username.from_string("to_school-fo-cool\"").isOk());
        assertFalse(Username.from_string("Robert'); DROP TABLE Students; --").isOk());

    }

    /**
     * Test for checking password validation.
     * @see Password
     */
    @Test
    public void test_password_validation() {

        // Valid Passwords.
        assertTrue(Password.from_string("Password1!").isOk());

        // Invalid Passwords.
        assertFalse(Password.from_string("").isOk());
        assertFalse(Password.from_string("PASSWORD").isOk());
        assertFalse(Password.from_string("password").isOk());
        assertFalse(Password.from_string("00000000").isOk());
        assertFalse(Password.from_string("!!!!!!!!").isOk());

    }

}