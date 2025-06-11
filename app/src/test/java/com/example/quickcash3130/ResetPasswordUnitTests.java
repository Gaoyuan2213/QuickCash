package com.example.quickcash3130;
import static org.junit.Assert.assertFalse;

import com.example.quickcash3130.core.user_attributes.Email;

import org.junit.Test;
public class ResetPasswordUnitTests {

    @Test
    public void validEmailTest() {
        Email.from_string("garfieldthecat@gmail.com").unwrap();
        Email.from_string("odiethedog@yahoo.com").unwrap();
        Email.from_string("jonthehuman@dal.ca").unwrap();

        assertFalse(Email.from_string("cat").isOk());
        assertFalse(Email.from_string("@dog").isOk());
        assertFalse(Email.from_string("").isOk());
    }

    @Test
    public void validNewPasswordTest() {

    }
}
