package com.gym.crm.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashesUseDifferentSaltsAndVerifyOnlyTheCorrectPassword() {
        final var first = hasher.hash("password");
        final var second = hasher.hash("password");

        assertNotEquals(first, second);
        assertTrue(hasher.matches("password", first));
        assertTrue(hasher.matches("password", second));
        assertFalse(hasher.matches("wrong", first));
    }

    @Test
    void plaintextAndMissingPasswordsAreNotAccepted() {
        assertFalse(hasher.matches("password", "password"));
        assertFalse(hasher.matches("password", null));
    }
}
