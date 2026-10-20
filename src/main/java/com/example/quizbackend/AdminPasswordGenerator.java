
package com.example.quizbackend;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class AdminPasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "Admin@123";
        String hashedPassword = encoder.encode(password);

        System.out.println("Hashed password: " + hashedPassword);
    }
}
