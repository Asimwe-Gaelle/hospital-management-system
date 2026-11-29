package com.hospital.hospital_management.repository;

import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdOrderByAppointmentDateTimeDesc(Long patientId);

    List<Appointment> findByDoctorIdOrderByAppointmentDateTimeDesc(Long doctorId);

    List<Appointment> findAllByOrderByAppointmentDateTimeDesc();

    boolean existsByDoctorIdAndAppointmentDateTimeAndStatusNotIn(
            Long doctorId,
            LocalDateTime appointmentDateTime,
            Collection<AppointmentStatus> statuses
    );
}