package com.example.doctor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DoctorServiceApplication
 *
 * Manages doctor profiles and available appointment slots.
 * Running on port 8082.
 *
 * Endpoints:
 *   GET  /api/doctors           - List all doctors
 *   POST /api/doctors           - Add a doctor
 *   GET  /api/doctors/{id}      - Get doctor by ID
 *   GET  /api/doctors/{id}/slots - Get available slots
 */
@SpringBootApplication
public class DoctorServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DoctorServiceApplication.class, args);
    }
}
