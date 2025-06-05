package com.example.quickcash3130;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
public class ResetPasswordUnitTests {

    @Test
    public void validEmailTest() {
        assertNull(ResetPassword.checkValidEmail("garfieldthecat@gmail.com"));
        assertNull(ResetPassword.checkValidEmail("odiethedog@yahoo.com"));
        assertNull(ResetPassword.checkValidEmail("jonthehuman@dal.ca"));

        assertNotNull(ResetPassword.checkValidEmail("cat"));
        assertNotNull(ResetPassword.checkValidEmail("@dog"));
        assertNotNull(ResetPassword.checkValidEmail(""));
    }

    @Test
    public void validNewPasswordTest() {

    }
}
