package com.example.auth.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void correctPasswordMatches() {
        byte[] salt = hasher.newSalt();
        byte[] hash = hasher.hash("correct horse", salt);

        assertEquals(32, hash.length);
        assertTrue(hasher.matches("correct horse", salt, hash));
        assertFalse(hasher.matches("wrong horse", salt, hash));
    }

    @Test
    void sameSaltGivesSameHash() {
        byte[] salt = new byte[16];
        assertArrayEquals(hasher.hash("password1", salt), hasher.hash("password1", salt));
    }
}
