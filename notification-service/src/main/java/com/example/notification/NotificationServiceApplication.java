package com.example.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * NotificationServiceApplication
 *
 * Simulates sending EMAIL, SMS, and PUSH notifications.
 * In production, replace the service internals with
 * SendGrid (email), Twilio (SMS), or Firebase (push).
 *
 * Running on port 8084.
 *
 * Endpoints:
 *   POST /api/notifications/send
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
