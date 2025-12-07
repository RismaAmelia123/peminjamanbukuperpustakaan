package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16; // 16 bytes = 128 bits
    private static final int ITERATIONS = 1000; // Number of hash iterations

    /**
     * Hashes a password with a randomly generated salt
     * @param password The plain text password
     * @return A string containing the salt and hashed password, separated by a colon
     */
    public static String hashPassword(String password) {
        try {
            // Generate a random salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);

            // Hash the password with the salt
            byte[] hashedPassword = hashPasswordWithSalt(password, salt);

            // Combine salt and hashed password with a separator
            String saltString = Base64.getEncoder().encodeToString(salt);
            String hashedPasswordString = Base64.getEncoder().encodeToString(hashedPassword);
            
            return saltString + ":" + hashedPasswordString;
        } catch (NoSuchAlgorithmException e) {
            // This should never happen as SHA-256 is always available
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies a password against a stored hash
     * @param password The plain text password to verify
     * @param storedHash The hash stored in the database (format: salt:hash)
     * @return true if the password matches the hash, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            if (storedHash == null || storedHash.isEmpty() || password == null) {
                return false;
            }

            // Split the stored hash to get salt and hash
            String[] parts = storedHash.split(":");
            if (parts.length != 2) {
                return false; // Invalid format
            }

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] storedHashBytes = Base64.getDecoder().decode(parts[1]);

            // Hash the provided password with the stored salt
            byte[] hashedPassword = hashPasswordWithSalt(password, salt);

            // Compare the hashes
            return MessageDigest.isEqual(hashedPassword, storedHashBytes);
        } catch (Exception e) {
            return false; // Return false if there's an error during verification
        }
    }

    /**
     * Internal method to hash a password with a given salt
     */
    private static byte[] hashPasswordWithSalt(String password, byte[] salt) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        
        // Add salt to the digest
        digest.update(salt);
        
        // Hash the password
        byte[] hash = digest.digest(password.getBytes());
        
        // Apply multiple iterations for additional security
        for (int i = 0; i < ITERATIONS - 1; i++) {
            digest.reset();
            hash = digest.digest(hash);
        }
        
        return hash;
    }
}