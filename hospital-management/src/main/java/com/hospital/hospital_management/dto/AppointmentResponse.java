package com.hospital.hospital_management.dto;

import com.hospital.hospital_management.enums.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        String patientNumber,
        String patientName,
        String doctorName,
        String specialization,
        String departmentName,
        LocalDateTime appointmentDateTime,
        String reason,
        AppointmentStatus status,
        LocalDateTime createdAt
) {
}