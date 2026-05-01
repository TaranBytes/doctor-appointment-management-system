package com.example.doctor.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String specialization;

    /**
     * Available appointment slots.
     * Each slot is a string like "2024-12-25 10:00" or "Monday 09:00".
     * Stored as comma-separated values in a single column for simplicity.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "doctor_slots", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "slot")
    @Builder.Default
    private List<String> availableSlots = new ArrayList<>();
}
