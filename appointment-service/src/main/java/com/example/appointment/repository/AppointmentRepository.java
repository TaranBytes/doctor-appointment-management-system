package com.example.appointment.repository;

import com.example.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** Check if a slot is already booked for a doctor (prevents double booking) */
    boolean existsByDoctorIdAndAppointmentTimeAndStatus(
            Long doctorId,
            String appointmentTime,
            Appointment.Status status
    );

    /** Get all appointments for a specific user */
    List<Appointment> findByUserId(Long userId);

    /** Get all appointments for a specific doctor */
    List<Appointment> findByDoctorId(Long doctorId);

    /** Get all BOOKED appointments */
    List<Appointment> findByStatus(Appointment.Status status);
}
