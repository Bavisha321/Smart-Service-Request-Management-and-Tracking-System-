package com.example.servicerequest.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-characters-long";
    private static final String OTHER_SECRET = "another-different-secret-key-with-32-plus-chars";

    @Test
    void generatesAndParsesToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60000);

        String token = jwtUtil.generateToken("user@example.com", "CUSTOMER");

        assertTrue(jwtUtil.isValid(token));
        assertEquals("user@example.com", jwtUtil.extractEmail(token));
        assertEquals("CUSTOMER", jwtUtil.extractRole(token));
    }

    @Test
    void rejectsTokenSignedWithDifferentSecret() {
        JwtUtil creator = new JwtUtil(SECRET, 60000);
        JwtUtil checker = new JwtUtil(OTHER_SECRET, 60000);

        String token = creator.generateToken("user@example.com", "ADMIN");

        assertFalse(checker.isValid(token));
    }

    @Test
    void rejectsExpiredToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, -1000);

        String token = jwtUtil.generateToken("user@example.com", "WORKER");

        assertFalse(jwtUtil.isValid(token));
    }

    @Test
    void rejectsGarbageText() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60000);

        assertFalse(jwtUtil.isValid("this-is-not-a-token"));
    }

    @Test
    void rejectsShortSecret() {
        assertThrows(IllegalStateException.class, () -> new JwtUtil("short", 60000));
    }
}