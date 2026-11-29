package com.hospital.hospital_management.dto;

import java.time.LocalDate;

public record PatientResponse(
        Long id,
        String patientNumber,
        String fullName,
        String email,
        LocalDate dateOfBirth,
        String gender,
        String phoneNumber,
        String address
) {
}
