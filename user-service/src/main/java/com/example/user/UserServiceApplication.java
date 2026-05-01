package com.example.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * UserServiceApplication
 *
 * Handles user registration, login, and JWT authentication.
 * Running on port 8081.
 *
 * Public endpoints:
 *   POST /api/auth/register
 *   POST /api/auth/login
 *
 * Protected endpoints (require JWT):
 *   GET /api/auth/users/{id}
 */
@SpringBootApplication
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
