package com.example.doctor.service;

import com.example.doctor.dto.DoctorDto;
import com.example.doctor.entity.Doctor;
import com.example.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService {

    private final DoctorRepository doctorRepository;

    // ── Get all doctors ───────────────────────────────────────────
    public List<DoctorDto.DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Add a new doctor ──────────────────────────────────────────
    public DoctorDto.DoctorResponse addDoctor(DoctorDto.CreateRequest request) {
        Doctor doctor = Doctor.builder()
                .name(request.getName())
                .specialization(request.getSpecialization())
                .availableSlots(request.getAvailableSlots() != null
                        ? request.getAvailableSlots()
                        : List.of())
                .build();

        Doctor saved = doctorRepository.save(doctor);
        log.info("Doctor added: {} ({})", saved.getName(), saved.getSpecialization());
        return toResponse(saved);
    }

    // ── Get doctor by ID ──────────────────────────────────────────
    public DoctorDto.DoctorResponse getDoctorById(Long id) {
        Doctor doctor = findOrThrow(id);
        return toResponse(doctor);
    }

    // ── Get available slots for a doctor ─────────────────────────
    public List<String> getAvailableSlots(Long doctorId) {
        Doctor doctor = findOrThrow(doctorId);
        return doctor.getAvailableSlots();
    }

    // ── Remove a slot (called by Appointment Service on booking) ──
    @Transactional
    public DoctorDto.DoctorResponse removeSlot(Long doctorId, String slot) {
        Doctor doctor = findOrThrow(doctorId);

        boolean removed = doctor.getAvailableSlots().remove(slot);
        if (!removed) {
            throw new IllegalArgumentException(
                    "Slot '" + slot + "' not available for doctor ID: " + doctorId);
        }

        Doctor saved = doctorRepository.save(doctor);
        log.info("Slot '{}' removed for doctor ID: {}", slot, doctorId);
        return toResponse(saved);
    }

    // ── Restore a slot (called on appointment cancellation) ───────
    @Transactional
    public DoctorDto.DoctorResponse restoreSlot(Long doctorId, String slot) {
        Doctor doctor = findOrThrow(doctorId);
        doctor.getAvailableSlots().add(slot);
        Doctor saved = doctorRepository.save(doctor);
        log.info("Slot '{}' restored for doctor ID: {}", slot, doctorId);
        return toResponse(saved);
    }

    // ── Private helpers ───────────────────────────────────────────
    private Doctor findOrThrow(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + id));
    }

    private DoctorDto.DoctorResponse toResponse(Doctor doctor) {
        return DoctorDto.DoctorResponse.builder()
                .id(doctor.getId())
                .name(doctor.getName())
                .specialization(doctor.getSpecialization())
                .availableSlots(doctor.getAvailableSlots())
                .build();
    }
}
