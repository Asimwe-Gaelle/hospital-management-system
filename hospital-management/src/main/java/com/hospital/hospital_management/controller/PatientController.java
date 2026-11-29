package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.PatientRequest;
import com.hospital.hospital_management.dto.PatientResponse;
import com.hospital.hospital_management.service.PatientService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/register")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<PatientResponse> registerPatient(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse response =
                patientService.registerPatient(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<List<PatientResponse>> getAllPatients() {

        List<PatientResponse> patients = patientService.getAllPatients();

        return ResponseEntity.ok(patients);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<PatientResponse> getPatientById(@PathVariable Long id) {

        PatientResponse response = patientService.getPatientById(id);

        return ResponseEntity.ok(response);
    }
}
