package com.example.doctor.controller;

import com.example.doctor.dto.DoctorDto;
import com.example.doctor.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Slf4j
public class DoctorController {

    private final DoctorService doctorService;

    /**
     * GET /api/doctors
     * Returns all doctors with their available slots.
     * Gateway exposes as: GET /doctor/api/doctors
     */
    @GetMapping
    public ResponseEntity<List<DoctorDto.DoctorResponse>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    /**
     * POST /api/doctors
     * Add a new doctor.
     * Gateway exposes as: POST /doctor/api/doctors
     */
    @PostMapping
    public ResponseEntity<DoctorDto.DoctorResponse> addDoctor(
            @Valid @RequestBody DoctorDto.CreateRequest request) {
        DoctorDto.DoctorResponse response = doctorService.addDoctor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/doctors/{id}
     * Get a single doctor by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DoctorDto.DoctorResponse> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    /**
     * GET /api/doctors/{id}/slots
     * Get available appointment slots for a doctor.
     * Gateway exposes as: GET /doctor/api/doctors/{id}/slots
     */
    @GetMapping("/{id}/slots")
    public ResponseEntity<List<String>> getAvailableSlots(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getAvailableSlots(id));
    }

    /**
     * DELETE /api/doctors/{id}/slots
     * Remove a slot after booking (called internally by Appointment Service).
     */
    @DeleteMapping("/{id}/slots")
    public ResponseEntity<DoctorDto.DoctorResponse> removeSlot(
            @PathVariable Long id,
            @RequestBody DoctorDto.SlotRequest request) {
        return ResponseEntity.ok(doctorService.removeSlot(id, request.getSlot()));
    }

    /**
     * POST /api/doctors/{id}/slots/restore
     * Restore a slot after cancellation (called internally by Appointment Service).
     */
    @PostMapping("/{id}/slots/restore")
    public ResponseEntity<DoctorDto.DoctorResponse> restoreSlot(
            @PathVariable Long id,
            @RequestBody DoctorDto.SlotRequest request) {
        return ResponseEntity.ok(doctorService.restoreSlot(id, request.getSlot()));
    }

    /**
     * GET /api/doctors/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "doctor-service"));
    }
}
