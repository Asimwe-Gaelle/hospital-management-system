package com.hospital.hospital_management.dto;

public record RegisterResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String message
){}