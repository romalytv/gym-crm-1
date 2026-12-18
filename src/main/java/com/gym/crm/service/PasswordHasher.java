package com.gym.crm.service;

import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordHasher {

    private static final String PREFIX = "{pbkdf2}";
    private final Pbkdf2PasswordEncoder encoder = new Pbkdf2PasswordEncoder(
            "", 16, 600_000, Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256);

    public String hash(String password) {
        return PREFIX + encoder.encode(password);
    }

    public boolean isEncoded(String storedPassword) {
        return storedPassword != null && storedPassword.startsWith(PREFIX);
    }

    public boolean matches(String password, String storedPassword) {
        return isEncoded(storedPassword)
                && encoder.matches(password, storedPassword.substring(PREFIX.length()));
    }
}
