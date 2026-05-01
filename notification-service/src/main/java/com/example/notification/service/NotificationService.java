package com.example.notification.service;

import com.example.notification.dto.NotificationDto;
import com.example.notification.entity.MedicalRecord;
import com.example.notification.repository.MedicalRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final MedicalRecordRepository medicalRecordRepository;

    public NotificationDto.MedicalRecordResponse createRecord(NotificationDto.CreateRecordRequest request) {
        MedicalRecord record = MedicalRecord.builder()
                .appointmentId(request.getAppointmentId())
                .userId(request.getUserId())
                .doctorId(request.getDoctorId())
                .diagnosis(request.getDiagnosis())
                .prescription(request.getPrescription())
                .followUpDate(request.getFollowUpDate())
                .notes(request.getNotes())
                .createdAt(LocalDateTime.now())
                .build();

        MedicalRecord saved = medicalRecordRepository.save(record);
        log.info("Medical record created: id={}, appointmentId={}", saved.getId(), saved.getAppointmentId());
        return toResponse(saved);
    }

    public List<NotificationDto.MedicalRecordResponse> getAllRecords() {
        return medicalRecordRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<NotificationDto.MedicalRecordResponse> getByUserId(Long userId) {
        return medicalRecordRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<NotificationDto.MedicalRecordResponse> getByAppointmentId(Long appointmentId) {
        return medicalRecordRepository.findByAppointmentIdOrderByCreatedAtDesc(appointmentId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private NotificationDto.MedicalRecordResponse toResponse(MedicalRecord entity) {
        return NotificationDto.MedicalRecordResponse.builder()
                .id(entity.getId())
                .appointmentId(entity.getAppointmentId())
                .userId(entity.getUserId())
                .doctorId(entity.getDoctorId())
                .diagnosis(entity.getDiagnosis())
                .prescription(entity.getPrescription())
                .followUpDate(entity.getFollowUpDate())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt() != null ? entity.getCreatedAt().toString() : null)
                .build();
    }
}
