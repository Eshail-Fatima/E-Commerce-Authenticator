package com.example.ecommerceauth.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // ✅ HASH PASSWORD
    public static String hashPassword(String password) {
        return encoder.encode(password);
    }

    // ✅ CHECK PASSWORD
    public static boolean checkPassword(String rawPassword, String hashedPassword) {
        return encoder.matches(rawPassword, hashedPassword);
    }
}