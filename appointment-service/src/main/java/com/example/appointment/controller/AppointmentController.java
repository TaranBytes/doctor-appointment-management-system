package com.example.appointment.controller;

import com.example.appointment.dto.AppointmentDto;
import com.example.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Slf4j
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * POST /api/appointments/book
     * Book a new appointment.
     * Gateway: POST /appointment/api/appointments/book
     *
     * Flow:
     *   1. Validates slot is available (calls doctor-service)
     *   2. Prevents double-booking (checks DB)
     *   3. Removes slot from doctor's availability
     *   4. Saves appointment
     *   5. Sends confirmation email (calls notification-service)
     */
    @PostMapping("/book")
    public ResponseEntity<AppointmentDto.AppointmentResponse> bookAppointment(
            @Valid @RequestBody AppointmentDto.BookRequest request) {
        log.info("Book request: userId={}, doctorId={}, slot={}",
                request.getUserId(), request.getDoctorId(), request.getAppointmentTime());
        AppointmentDto.AppointmentResponse response = appointmentService.bookAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * DELETE /api/appointments/cancel/{id}
     * Cancel an existing appointment.
     * Gateway: DELETE /appointment/api/appointments/cancel/{id}
     *
     * Flow:
     *   1. Marks appointment as CANCELLED
     *   2. Restores slot to doctor's availability
     *   3. Sends cancellation email
     */
    @DeleteMapping("/cancel/{id}")
    public ResponseEntity<AppointmentDto.AppointmentResponse> cancelAppointment(
            @PathVariable Long id) {
        log.info("Cancel request for appointment ID: {}", id);
        AppointmentDto.AppointmentResponse response = appointmentService.cancelAppointment(id);
        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/appointments/confirm/{id}
     * Confirm an existing appointment.
     * Gateway: PATCH /appointment/api/appointments/confirm/{id}
     */
    @PatchMapping("/confirm/{id}")
    public ResponseEntity<AppointmentDto.AppointmentResponse> confirmAppointment(
            @PathVariable Long id) {
        log.info("Confirm request for appointment ID: {}", id);
        AppointmentDto.AppointmentResponse response = appointmentService.confirmAppointment(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/appointments
     * Get all appointments.
     * Gateway: GET /appointment/api/appointments
     */
    @GetMapping
    public ResponseEntity<List<AppointmentDto.AppointmentResponse>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    /**
     * GET /api/appointments/user/{userId}
     * Get all appointments for a specific user.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AppointmentDto.AppointmentResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByUser(userId));
    }

    /**
     * GET /api/appointments/doctor/{doctorId}
     * Get all appointments for a specific doctor.
     */
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentDto.AppointmentResponse>> getByDoctor(
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(doctorId));
    }

    /**
     * GET /api/appointments/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "appointment-service"));
    }
}
