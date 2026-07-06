package com.myanatomy.sandboxpro.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Utility class to help debug password issues
 * Run this main method to generate BCrypt hashes for testing
 */
public class PasswordDebugUtil {

    public static void main(String[] args) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        
        // Test passwords
        String[] passwords = {
            "Admin@123",
            "admin123",
            "password"
        };
        
        System.out.println("=== BCrypt Password Hashes ===");
        for (String password : passwords) {
            String hash = passwordEncoder.encode(password);
            System.out.println("\nPassword: " + password);
            System.out.println("Hash: " + hash);
            System.out.println("Verify: " + passwordEncoder.matches(password, hash));
        }
        
        // Test if a known hash matches
        System.out.println("\n=== Testing Known Hash ===");
        String knownHash = "$2a$10$Oya.VLfTJXKXnwZWsRO.6uO416E70OyOzGN2G65h7LAhH1j9AV9ta";
        String[] testPasswords = {
            "Admin@123",
            "admin123", 
            "password",
            "admin",
            "123456"
        };
        
        System.out.println("Testing hash: " + knownHash);
        for (String pwd : testPasswords) {
            boolean matches = passwordEncoder.matches(pwd, knownHash);
            System.out.println(pwd + " -> " + matches);
        }
    }
}
