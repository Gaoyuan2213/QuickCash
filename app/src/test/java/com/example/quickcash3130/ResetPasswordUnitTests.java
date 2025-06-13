package com.example.quickcash3130;
import static org.junit.Assert.assertFalse;

import com.example.quickcash3130.Core.UserAttributes.Email;

import org.junit.Test;
public class ResetPasswordUnitTests {

    @Test
    public void validEmailTest() {
        Email.fromString("garfieldthecat@gmail.com").unwrap();
        Email.fromString("odiethedog@yahoo.com").unwrap();
        Email.fromString("jonthehuman@dal.ca").unwrap();

        assertFalse(Email.fromString("cat").isOk());
        assertFalse(Email.fromString("@dog").isOk());
        assertFalse(Email.fromString("").isOk());
    }

    @Test
    public void validNewPasswordTest() {

    }
}