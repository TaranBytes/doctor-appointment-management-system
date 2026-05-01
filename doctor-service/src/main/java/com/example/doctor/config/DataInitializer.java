package com.example.doctor.config;

import com.example.doctor.entity.Doctor;
import com.example.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeds the H2 database with sample doctors on every startup.
 * This makes it easy to test without manual POST /api/doctors calls.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final DoctorRepository doctorRepository;

    @Override
    public void run(String... args) {
        if (doctorRepository.count() == 0) {
            List<Doctor> doctors = List.of(
                Doctor.builder()
                    .name("Dr. Sarah Johnson")
                    .specialization("Cardiology")
                    .availableSlots(new ArrayList<>(List.of(
                        "2024-12-26 09:00", "2024-12-26 11:00",
                        "2024-12-27 10:00", "2024-12-27 14:00"
                    )))
                    .build(),
                Doctor.builder()
                    .name("Dr. Michael Chen")
                    .specialization("Dermatology")
                    .availableSlots(new ArrayList<>(List.of(
                        "2024-12-26 10:00", "2024-12-26 15:00",
                        "2024-12-28 09:00", "2024-12-28 13:00"
                    )))
                    .build(),
                Doctor.builder()
                    .name("Dr. Priya Sharma")
                    .specialization("Pediatrics")
                    .availableSlots(new ArrayList<>(List.of(
                        "2024-12-27 09:00", "2024-12-27 11:00",
                        "2024-12-29 10:00", "2024-12-29 15:00"
                    )))
                    .build(),
                Doctor.builder()
                    .name("Dr. James Williams")
                    .specialization("Orthopedics")
                    .availableSlots(new ArrayList<>(List.of(
                        "2024-12-26 14:00", "2024-12-26 16:00",
                        "2024-12-30 09:00", "2024-12-30 11:00"
                    )))
                    .build()
            );

            doctorRepository.saveAll(doctors);
            log.info("✅ Seeded {} sample doctors into database", doctors.size());
        }
    }
}
