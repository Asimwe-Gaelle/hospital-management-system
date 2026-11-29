package com.hospital.hospital_management.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        String email,
        String role) {

    public LoginResponse(String accessToken, String email, String role) {
        this(accessToken, "Bearer", email, role);
    }
}