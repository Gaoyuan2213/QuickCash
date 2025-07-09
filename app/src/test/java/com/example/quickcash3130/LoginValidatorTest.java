package com.example.quickcash3130;


import org.junit.Test;
import static org.junit.Assert.*;

import com.example.quickcash3130.model.userattribute.Email;
import com.example.quickcash3130.model.userattribute.Password;
import com.example.quickcash3130.model.userattribute.Username;

public class LoginValidatorTest {

    @Test
    public void validEmail_returnsOk() {
        assertTrue("Email should be valid", Email.fromString("test@example.com").isOk());
    }

    @Test
    public void invalidEmail_returnsErr() {
        assertFalse("Email should be invalid", Email.fromString("test@wrong").isOk());
    }

    @Test
    public void validPassword_returnsOk() {
        assertTrue("Password should be valid", Password.fromString("Valid123!").isOk());
    }

    @Test
    public void invalidPassword_returnsErr() {
        assertFalse("Password should be invalid", Password.fromString("bad").isOk());
    }

    @Test
    public void validUsername_returnsOk() {
        assertTrue("Username should be valid", Username.fromString("Zeph123").isOk());
    }

    @Test
    public void invalidUsername_tooShort_returnsErr() {
        assertFalse("Username should be invalid", Username.fromString("Z1").isOk());
    }

    @Test
    public void invalidUsername_hasSpecialChar_returnsErr() {
        assertFalse("Username should be invalid", Username.fromString("Zeph@123").isOk());
    }
}