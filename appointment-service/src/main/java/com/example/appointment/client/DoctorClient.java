package com.example.appointment.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feign client that calls the doctor-service via Eureka load balancing.
 * The name "doctor-service" must match spring.application.name in that service.
 */
@FeignClient(name = "doctor-service", fallback = DoctorClient.DoctorClientFallback.class)
public interface DoctorClient {

    @GetMapping("/api/doctors/{id}")
    ResponseEntity<DoctorResponse> getDoctorById(@PathVariable("id") Long id);

    @GetMapping("/api/doctors/{id}/slots")
    ResponseEntity<List<String>> getAvailableSlots(@PathVariable("id") Long id);

    @DeleteMapping("/api/doctors/{id}/slots")
    ResponseEntity<DoctorResponse> removeSlot(
            @PathVariable("id") Long id,
            @RequestBody SlotRequest request
    );

    @PostMapping("/api/doctors/{id}/slots/restore")
    ResponseEntity<DoctorResponse> restoreSlot(
            @PathVariable("id") Long id,
            @RequestBody SlotRequest request
    );

    // ── Inner DTOs matching doctor-service responses ──────────────
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    class DoctorResponse {
        private Long id;
        private String name;
        private String specialization;
        private List<String> availableSlots;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    class SlotRequest {
        private String slot;
    }

    // ── Fallback: if doctor-service is down ───────────────────────
    class DoctorClientFallback implements DoctorClient {
        @Override
        public ResponseEntity<DoctorResponse> getDoctorById(Long id) {
            throw new RuntimeException("Doctor Service is unavailable. Please try again later.");
        }

        @Override
        public ResponseEntity<List<String>> getAvailableSlots(Long id) {
            throw new RuntimeException("Doctor Service is unavailable. Please try again later.");
        }

        @Override
        public ResponseEntity<DoctorResponse> removeSlot(Long id, SlotRequest request) {
            throw new RuntimeException("Doctor Service is unavailable. Could not remove slot.");
        }

        @Override
        public ResponseEntity<DoctorResponse> restoreSlot(Long id, SlotRequest request) {
            throw new RuntimeException("Doctor Service is unavailable. Could not restore slot.");
        }
    }
}
