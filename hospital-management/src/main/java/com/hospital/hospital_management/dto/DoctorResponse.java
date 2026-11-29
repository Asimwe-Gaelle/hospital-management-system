package com.hospital.hospital_management.dto;

public record DoctorResponse(
        Long id,
        String licenseNumber,
        String fullName,
        String email,
        String specialization,
        String qualification,
        Integer yearsOfExperience,
        String departmentName,
        boolean active
) {
}
