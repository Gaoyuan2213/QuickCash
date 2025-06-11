package com.example.quickcash3130;


import org.junit.Test;
import static org.junit.Assert.*;

import com.example.quickcash3130.core.user_attributes.Email;
import com.example.quickcash3130.core.user_attributes.Password;
import com.example.quickcash3130.core.user_attributes.Username;

public class LoginValidatorTest {

    @Test
    public void validEmail_returnsTrue() {
        assertTrue(Email.from_string("test@example.com").isOk());
    }

    @Test
    public void invalidEmail_returnsError() {
        assertFalse(Email.from_string("test@wrong").isOk());
    }

    @Test
    public void validPassword_returnsTrue() {
        Password.from_string("Valid123!").unwrap();
    }

    @Test
    public void invalidPassword_returnsFalse() {
        assertFalse(Password.from_string("bad").isOk());
    }

    @Test
    public void validUsername_returnsNull() {
        assertTrue(Username.from_string("Zeph123").isOk());
    }

    @Test
    public void invalidUsername_tooShort_returnsError() {
        assertFalse(Username.from_string("Z1").isOk());
    }

    @Test
    public void invalidUsername_hasSpecialChar_returnsError() {
        assertFalse(Username.from_string("Zeph@123").isOk());
    }
}
