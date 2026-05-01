package com.example.doctor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class DoctorDto {

    // ── Create/Add Doctor Request ─────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {

        @NotBlank(message = "Doctor name is required")
        private String name;

        @NotBlank(message = "Specialization is required")
        private String specialization;

        private List<String> availableSlots;
    }

    // ── Doctor Response ───────────────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DoctorResponse {
        private Long id;
        private String name;
        private String specialization;
        private List<String> availableSlots;
    }

    // ── Slot Removal Request (used by appointment service) ────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SlotRequest {
        private String slot;
    }
}
