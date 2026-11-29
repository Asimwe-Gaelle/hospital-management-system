package com.hospital.hospital_management.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentRequest(

        @NotNull(message = "Doctor ID is required")
        Long doctorId,

        @NotNull(message = "Appointment date and time are required")
        @Future(message = "Appointment date and time must be in the future")
        LocalDateTime appointmentDateTime,

        @NotBlank(message = "Appointment reason is required")
        @Size(max = 500, message = "Reason must not exceed 500 characters")
        String reason

) {
}