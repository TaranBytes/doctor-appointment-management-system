package com.example.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class NotificationDto {

    // ── Create Medical Record Request ─────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRecordRequest {
        @NotNull(message = "Appointment ID is required")
        private Long appointmentId;

        @NotNull(message = "User ID is required")
        private Long userId;

        @NotNull(message = "Doctor ID is required")
        private Long doctorId;

        @NotBlank(message = "Diagnosis is required")
        private String diagnosis;

        @NotBlank(message = "Prescription is required")
        private String prescription;

        private String followUpDate;
        private String notes;
    }

    // ── Medical Record Response ───────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MedicalRecordResponse {
        private String id;
        private Long appointmentId;
        private Long userId;
        private Long doctorId;
        private String diagnosis;
        private String prescription;
        private String followUpDate;
        private String notes;
        private String createdAt;
    }
}
