package com.mycompany.oop.core.finals.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Purpose: Cryptographic utility for generating random salts, hashing passwords with PBKDF2-HMAC-SHA256,
 * and verifying passwords in constant time.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private static security constants ({@code ITERATIONS}, {@code KEY_LENGTH},
 *   {@code SALT_LENGTH}, {@code RANDOM}, {@code ALGORITHM}) protect cryptographic parameters.
 * - Abstraction: Hides PBKDF2 key-derivation, Base64 encoding, and constant-time digest comparison
 *   behind simple {@code generateSalt()}, {@code hashPassword(...)}, and {@code verifyPassword(...)} methods.
 */
public class PasswordUtil { // Utility class for secure password hashing and verification

    private static final int ITERATIONS = 310000; // [OOP: Encapsulation] PBKDF2 iteration count stored privately
    private static final int KEY_LENGTH = 256; // [OOP: Encapsulation] Derived key length in bits stored privately
    private static final int SALT_LENGTH = 16; // [OOP: Encapsulation] Salt byte length stored privately

    private static final SecureRandom RANDOM = new SecureRandom(); // [OOP: Encapsulation] Cryptographically strong RNG instance

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256"; // [OOP: Encapsulation] Key-derivation algorithm identifier

    public static String generateSalt() { // [OOP: Abstraction] Generates a random Base64-encoded salt
        byte[] salt = new byte[SALT_LENGTH]; // Allocates byte array for the salt
        RANDOM.nextBytes(salt); // Fills array with cryptographically random bytes

        return Base64.getEncoder().encodeToString(salt); // Encodes salt bytes as a Base64 string
    }

    public static String hashPassword(String password, String salt) // [OOP: Abstraction] Hashes a plaintext password with the given Base64 salt
            throws GeneralSecurityException { // Declares cryptographic exception

        PBEKeySpec spec = new PBEKeySpec( // Builds PBKDF2 key specification
            password.toCharArray(), // Converts password to char array
            Base64.getDecoder().decode(salt), // Decodes Base64 salt back to bytes
            ITERATIONS, // Supplies iteration count
            KEY_LENGTH // Supplies desired key length in bits
        );

        try { // Ensures sensitive password chars are cleared in finally
            SecretKeyFactory factory = // Declares SecretKeyFactory reference
                SecretKeyFactory.getInstance(ALGORITHM); // Obtains PBKDF2WithHmacSHA256 factory

            byte[] hash = factory.generateSecret(spec).getEncoded(); // Derives the hashed key bytes

            return Base64.getEncoder().encodeToString(hash); // Returns Base64-encoded password hash

        } finally { // Cleanup block always executed
            spec.clearPassword(); // Wipes plaintext password characters from memory
        }
    }

    public static boolean verifyPassword( // [OOP: Abstraction] Verifies a candidate password against a stored salt and hash
            String password, String salt, String storedHash) // Candidate password, Base64 salt, and stored hash parameters
            throws GeneralSecurityException { // Declares cryptographic exception

        String calculatedHash = hashPassword(password, salt); // Computes hash for the candidate password

        byte[] calculatedBytes = // Decodes computed hash for byte-level comparison
            Base64.getDecoder().decode(calculatedHash); // Base64-decodes computed hash

        byte[] storedBytes = // Decodes stored hash for byte-level comparison
            Base64.getDecoder().decode(storedHash); // Base64-decodes stored hash

        return MessageDigest.isEqual(calculatedBytes, storedBytes); // Performs constant-time comparison to prevent timing attacks
    }
}
