package com.example.notification.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "medical_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecord {
    @Id
    private String id;
    private Long appointmentId;
    private Long userId;
    private Long doctorId;
    private String diagnosis;
    private String prescription;
    private String followUpDate;
    private String notes;
    private LocalDateTime createdAt;
}
