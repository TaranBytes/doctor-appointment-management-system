package com.example.notification.controller;

import com.example.notification.dto.NotificationDto;
import com.example.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<NotificationDto.MedicalRecordResponse> createRecord(
            @Valid @RequestBody NotificationDto.CreateRecordRequest request) {
        NotificationDto.MedicalRecordResponse response = notificationService.createRecord(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<NotificationDto.MedicalRecordResponse>> getAllRecords() {
        return ResponseEntity.ok(notificationService.getAllRecords());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationDto.MedicalRecordResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getByUserId(userId));
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<List<NotificationDto.MedicalRecordResponse>> getByAppointment(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(notificationService.getByAppointmentId(appointmentId));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "medical-record-service"));
    }
}
