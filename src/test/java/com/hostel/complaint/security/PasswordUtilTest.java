package com.hostel.complaint.security;

import com.hostel.complaint.util.PasswordUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Password Cryptography & Security Tests")
public class PasswordUtilTest {

    @Test
    @DisplayName("Should hash and verify password accurately")
    public void testHashAndVerify() {
        String plain = "SecretHostelPass2026!";
        String hash = PasswordUtil.hashPassword(plain);

        assertNotNull(hash);
        assertNotEquals(plain, hash);
        assertTrue(hash.contains(":"), "Hash should contain salt separation delimiter");

        assertTrue(PasswordUtil.verifyPassword(plain, hash), "Password should verify with original hash");
        assertFalse(PasswordUtil.verifyPassword("WrongPassword123", hash), "Wrong password must be rejected");
    }

    @Test
    @DisplayName("Multiple hashes of same password should have unique salts")
    public void testSaltUniqueness() {
        String plain = "student123";
        String hash1 = PasswordUtil.hashPassword(plain);
        String hash2 = PasswordUtil.hashPassword(plain);

        assertNotEquals(hash1, hash2, "Distinct salts must produce distinct hash strings");
        assertTrue(PasswordUtil.verifyPassword(plain, hash1));
        assertTrue(PasswordUtil.verifyPassword(plain, hash2));
    }

    @Test
    @DisplayName("Invalid inputs should be rejected safely")
    public void testInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
        assertFalse(PasswordUtil.verifyPassword(null, "someHash"));
        assertFalse(PasswordUtil.verifyPassword("pass", null));
        assertFalse(PasswordUtil.verifyPassword("pass", "malformedHash"));
    }
}
