package com.example.appointment.service;

import com.example.appointment.client.DoctorClient;
import com.example.appointment.dto.AppointmentDto;
import com.example.appointment.entity.Appointment;
import com.example.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorClient doctorClient;

    // ── Book an Appointment ───────────────────────────────────────
    @Transactional
    public AppointmentDto.AppointmentResponse bookAppointment(AppointmentDto.BookRequest request) {

        // 1. Verify the doctor exists and get their details
        DoctorClient.DoctorResponse doctor;
        try {
            doctor = doctorClient.getDoctorById(request.getDoctorId()).getBody();
        } catch (Exception e) {
            throw new RuntimeException("Could not reach Doctor Service: " + e.getMessage());
        }

        if (doctor == null) {
            throw new IllegalArgumentException("Doctor not found with ID: " + request.getDoctorId());
        }

        // 2. Check the requested slot is actually available
        boolean slotAvailable = doctor.getAvailableSlots() != null
                && doctor.getAvailableSlots().contains(request.getAppointmentTime());

        if (!slotAvailable) {
            throw new IllegalArgumentException(
                "Slot '" + request.getAppointmentTime() + "' is not available for Dr. " + doctor.getName() +
                ". Available slots: " + doctor.getAvailableSlots()
            );
        }

        // 3. Prevent double-booking — check DB for existing BOOKED appointment at same slot
        boolean alreadyBooked = appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(
                request.getDoctorId(),
                request.getAppointmentTime(),
                Appointment.Status.BOOKED
        );

        if (alreadyBooked) {
            throw new IllegalStateException(
                "Slot '" + request.getAppointmentTime() + "' is already booked for Dr. " + doctor.getName()
            );
        }

        // 4. Remove the slot from the doctor's available slots
        try {
            doctorClient.removeSlot(
                request.getDoctorId(),
                DoctorClient.SlotRequest.builder()
                    .slot(request.getAppointmentTime())
                    .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to reserve slot: " + e.getMessage());
        }

        // 5. Persist the appointment
        Appointment appointment = Appointment.builder()
                .userId(request.getUserId())
                .doctorId(request.getDoctorId())
                .appointmentTime(request.getAppointmentTime())
                .patientName(request.getPatientName())
                .patientEmail(request.getPatientEmail())
                .doctorName(doctor.getName())
                .status(Appointment.Status.BOOKED)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        log.info("✅ Appointment booked: ID={}, Patient={}, Doctor={}, Slot={}",
                saved.getId(), saved.getPatientName(), saved.getDoctorName(), saved.getAppointmentTime());

        return toResponse(saved);
    }

    // ── Cancel an Appointment ─────────────────────────────────────
    @Transactional
    public AppointmentDto.AppointmentResponse cancelAppointment(Long appointmentId) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Appointment not found with ID: " + appointmentId));

        if (appointment.getStatus() == Appointment.Status.CANCELLED) {
            throw new IllegalStateException("Appointment ID " + appointmentId + " is already cancelled.");
        }

        // Mark as cancelled
        appointment.setStatus(Appointment.Status.CANCELLED);
        Appointment saved = appointmentRepository.save(appointment);
        log.info("❌ Appointment cancelled: ID={}", appointmentId);

        // Restore the slot back to the doctor
        try {
            doctorClient.restoreSlot(
                appointment.getDoctorId(),
                DoctorClient.SlotRequest.builder()
                    .slot(appointment.getAppointmentTime())
                    .build()
            );
            log.info("🔄 Slot '{}' restored for doctor ID={}",
                    appointment.getAppointmentTime(), appointment.getDoctorId());
        } catch (Exception e) {
            log.warn("⚠️ Could not restore slot to doctor (appointment still cancelled): {}", e.getMessage());
        }

        return toResponse(saved);
    }

    // ── Confirm an Appointment ─────────────────────────────────────
    @Transactional
    public AppointmentDto.AppointmentResponse confirmAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Appointment not found with ID: " + appointmentId));

        if (appointment.getStatus() == Appointment.Status.CANCELLED) {
            throw new IllegalStateException("Cancelled appointment cannot be confirmed.");
        }

        if (appointment.getStatus() == Appointment.Status.CONFIRMED) {
            throw new IllegalStateException("Appointment ID " + appointmentId + " is already confirmed.");
        }

        appointment.setStatus(Appointment.Status.CONFIRMED);
        Appointment saved = appointmentRepository.save(appointment);
        log.info("✅ Appointment confirmed: ID={}", appointmentId);

        return toResponse(saved);
    }

    // ── Get all appointments ──────────────────────────────────────
    public List<AppointmentDto.AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get appointments by user ID ───────────────────────────────
    public List<AppointmentDto.AppointmentResponse> getAppointmentsByUser(Long userId) {
        return appointmentRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get appointments by doctor ID ─────────────────────────────
    public List<AppointmentDto.AppointmentResponse> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Private helpers ───────────────────────────────────────────
    private AppointmentDto.AppointmentResponse toResponse(Appointment a) {
        return AppointmentDto.AppointmentResponse.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .doctorId(a.getDoctorId())
                .doctorName(a.getDoctorName())
                .patientName(a.getPatientName())
                .patientEmail(a.getPatientEmail())
                .appointmentTime(a.getAppointmentTime())
                .status(a.getStatus().name())
                .createdAt(a.getCreatedAt())
                .build();
    }

}
