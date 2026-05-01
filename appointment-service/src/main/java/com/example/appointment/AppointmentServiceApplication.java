package com.example.appointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * AppointmentServiceApplication — Core booking engine.
 *
 * Running on port 8083.
 *
 * Calls:
 *   → doctor-service      (verify slot, remove/restore slot)
 *   → notification-service (send confirmation/cancellation email)
 *
 * Endpoints:
 *   POST   /api/appointments/book
 *   DELETE /api/appointments/cancel/{id}
 *   GET    /api/appointments
 *   GET    /api/appointments/user/{userId}
 *   GET    /api/appointments/doctor/{doctorId}
 */
@SpringBootApplication
@EnableFeignClients
public class AppointmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppointmentServiceApplication.class, args);
    }
}
