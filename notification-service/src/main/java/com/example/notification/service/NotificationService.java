package com.example.notification.service;

import com.example.notification.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NotificationService {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Map<Long, NotificationDto.MedicalRecordResponse> records = new ConcurrentHashMap<>();

    public NotificationDto.MedicalRecordResponse createRecord(NotificationDto.CreateRecordRequest request) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        NotificationDto.MedicalRecordResponse record = NotificationDto.MedicalRecordResponse.builder()
                .id(idGenerator.getAndIncrement())
                .appointmentId(request.getAppointmentId())
                .userId(request.getUserId())
                .doctorId(request.getDoctorId())
                .diagnosis(request.getDiagnosis())
                .prescription(request.getPrescription())
                .followUpDate(request.getFollowUpDate())
                .notes(request.getNotes())
                .createdAt(timestamp)
                .build();

        records.put(record.getId(), record);
        log.info("🩺 Medical record created: id={}, appointmentId={}", record.getId(), record.getAppointmentId());
        return record;
    }

    public List<NotificationDto.MedicalRecordResponse> getAllRecords() {
        return records.values().stream()
                .sorted(Comparator.comparing(NotificationDto.MedicalRecordResponse::getId))
                .collect(Collectors.toList());
    }

    public List<NotificationDto.MedicalRecordResponse> getByUserId(Long userId) {
        return records.values().stream()
                .filter(r -> userId.equals(r.getUserId()))
                .sorted(Comparator.comparing(NotificationDto.MedicalRecordResponse::getId))
                .collect(Collectors.toList());
    }

    public List<NotificationDto.MedicalRecordResponse> getByAppointmentId(Long appointmentId) {
        return records.values().stream()
                .filter(r -> appointmentId.equals(r.getAppointmentId()))
                .sorted(Comparator.comparing(NotificationDto.MedicalRecordResponse::getId))
                .collect(Collectors.toList());
    }
}
