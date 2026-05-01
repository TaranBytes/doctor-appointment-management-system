package com.example.appointment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "appointments",
    uniqueConstraints = {
        // Prevent double-booking: same doctor, same time slot
        @UniqueConstraint(
            name = "uk_doctor_slot",
            columnNames = {"doctor_id", "appointment_time"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    /** The booked slot, e.g. "2024-12-26 09:00" */
    @Column(name = "appointment_time", nullable = false)
    private String appointmentTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.BOOKED;

    /** Patient's name — stored for notification without extra service call */
    @Column(name = "patient_name")
    private String patientName;

    /** Patient's email — stored for notification */
    @Column(name = "patient_email")
    private String patientEmail;

    /** Doctor's name — stored for notification */
    @Column(name = "doctor_name")
    private String doctorName;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum Status {
        BOOKED, CONFIRMED, CANCELLED, COMPLETED
    }
}
