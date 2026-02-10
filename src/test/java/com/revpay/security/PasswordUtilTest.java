package com.revpay.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilTest {

    @Test
    void testPasswordHashAndVerify() {

        String plainPassword = "revpay@123";

        // hash password
        String hashed = PasswordUtil.hash(plainPassword);

        // hash should not be null
        assertNotNull(hashed);

        // correct password should verify
        assertTrue(PasswordUtil.verify(plainPassword, hashed));

        // wrong password should fail
        assertFalse(PasswordUtil.verify("wrong@123", hashed));
    }
}
