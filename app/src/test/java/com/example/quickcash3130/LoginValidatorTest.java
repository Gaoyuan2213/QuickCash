package com.example.quickcash3130;


import org.junit.Test;
import static org.junit.Assert.*;

import com.example.quickcash3130.Core.UserAttributes.Email;
import com.example.quickcash3130.Core.UserAttributes.Password;
import com.example.quickcash3130.Core.UserAttributes.Username;

public class LoginValidatorTest {

    @Test
    public void validEmail_returnsTrue() {
        assertTrue(Email.fromString("test@example.com").isOk());
    }

    @Test
    public void invalidEmail_returnsError() {
        assertFalse(Email.fromString("test@wrong").isOk());
    }

    @Test
    public void validPassword_returnsTrue() {
        Password.fromString("Valid123!").unwrap();
    }

    @Test
    public void invalidPassword_returnsFalse() {
        assertFalse(Password.fromString("bad").isOk());
    }

    @Test
    public void validUsername_returnsNull() {
        assertTrue(Username.fromString("Zeph123").isOk());
    }

    @Test
    public void invalidUsername_tooShort_returnsError() {
        assertFalse(Username.fromString("Z1").isOk());
    }

    @Test
    public void invalidUsername_hasSpecialChar_returnsError() {
        assertFalse(Username.fromString("Zeph@123").isOk());
    }
}