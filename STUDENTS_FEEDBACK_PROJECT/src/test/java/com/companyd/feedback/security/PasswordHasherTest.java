package com.companyd.feedback.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests for PasswordHasher (TC-SEC-01 to TC-SEC-04, FR24).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class PasswordHasherTest {

    @Test
    public void correctPasswordMatches() { // TC-SEC-01
        String hash = PasswordHasher.hash("Admin@2026");
        assertTrue(PasswordHasher.matches("Admin@2026", hash));
    }

    @Test
    public void wrongPasswordFails() { // TC-SEC-02
        String hash = PasswordHasher.hash("Admin@2026");
        assertFalse(PasswordHasher.matches("admin@2026", hash));
        assertFalse(PasswordHasher.matches(null, hash));
    }

    @Test
    public void saltMakesEveryHashDifferent() { // TC-SEC-03
        String first = PasswordHasher.hash("Same1234");
        String second = PasswordHasher.hash("Same1234");
        assertNotEquals(first, second);
        assertFalse(first.contains("Same1234"));
    }

    @Test
    public void passwordRules() { // TC-SEC-04
        assertNull(PasswordHasher.checkStrength("Lic12345"));
        assertTrue(PasswordHasher.checkStrength("short1") != null);
        assertTrue(PasswordHasher.checkStrength("onlyletters") != null);
    }
}
