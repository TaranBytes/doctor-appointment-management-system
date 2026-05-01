package com.example.appointment.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class AppointmentDto {

    // ── Book Appointment Request ───────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookRequest {

        @NotNull(message = "User ID is required")
        private Long userId;

        @NotNull(message = "Doctor ID is required")
        private Long doctorId;

        @NotBlank(message = "Appointment time is required (e.g. '2024-12-26 09:00')")
        private String appointmentTime;

        @NotBlank(message = "Patient name is required")
        private String patientName;

        @NotBlank(message = "Patient email is required")
        @Email(message = "Must be a valid email")
        private String patientEmail;
    }

    // ── Appointment Response ──────────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AppointmentResponse {
        private Long id;
        private Long userId;
        private Long doctorId;
        private String doctorName;
        private String patientName;
        private String patientEmail;
        private String appointmentTime;
        private String status;
        private LocalDateTime createdAt;
    }
}
