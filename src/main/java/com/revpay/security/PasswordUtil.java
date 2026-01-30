package com.revpay.security;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    public static String hash(String plainText) {
        return BCrypt.hashpw(plainText, BCrypt.gensalt());
    }

    public static boolean verify(String plainText, String hashedText) {
        return BCrypt.checkpw(plainText, hashedText);
    }
}
