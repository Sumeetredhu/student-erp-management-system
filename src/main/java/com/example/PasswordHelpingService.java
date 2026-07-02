//package com.example;
//
//import java.security.MessageDigest;
//
//public class PasswordUtil {
//
//    public static String hashPassword(String password) {
//        try {
//            MessageDigest md = MessageDigest.getInstance("SHA-256");
//            byte[] hashed = md.digest(password.getBytes("UTF-8"));
//
//            StringBuilder sb = new StringBuilder();
//            for (byte b : hashed) {
//                sb.append(String.format("%02x", b));
//            }
//            return sb.toString();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error hashing password", e);
//        }
//    }
//}

package com.example;


import org.mindrot.jbcrypt.BCrypt;


public class PasswordHelpingService {

    /**
     * Hashes a password using bcrypt.
     * @param plainTextPassword The password to hash.
     * @return A string containing the salt and hash.
     */
    public static String hashPassword(String plainTextPassword) {
        // BCrypt.gensalt() automatically creates a random salt
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());
    }

    /**
     * Checks a plain text password against a stored bcrypt hash.
     * @param plainTextPassword The password the user typed in.
     * @param storedHash The hash from the database (e.g., users_auth.password_hash).
     * @return true if the password matches, false otherwise.
     */
    public static boolean checkPassword(String plainTextPassword, String storedHash) {
        if (storedHash == null || !storedHash.startsWith("$2a$")) {
            // This is not a valid bcrypt hash
            return false;
        }

        try {
            return BCrypt.checkpw(plainTextPassword, storedHash);
        } catch (Exception e) {
            // Catch potential errors if the hash is malformed
            return false;
        }
    }
    /**
     * A main method to generate a new hash.
     * Run this file ONCE to get a hash.
     */
    public static void main(String[] args) {
        String passwordToHash = "instructor"; // The password you want to use
        String newHash = hashPassword(passwordToHash);

        System.out.println("--- Your New Hash for 'admin' ---");
        System.out.println(newHash);
        System.out.println("--- Copy the hash above (starts with $2a$) ---");
    }
}
