package com.example.notification.repository;

import com.example.notification.entity.MedicalRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends MongoRepository<MedicalRecord, String> {
    List<MedicalRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<MedicalRecord> findByAppointmentIdOrderByCreatedAtDesc(Long appointmentId);
}
