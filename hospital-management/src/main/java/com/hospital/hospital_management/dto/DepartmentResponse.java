package com.hospital.hospital_management.dto;

public record DepartmentResponse(
        Long id,
        String name,
        String description,
        boolean active
) {
}