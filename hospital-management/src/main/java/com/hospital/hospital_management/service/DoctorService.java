
package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.DoctorRequest;
import com.hospital.hospital_management.dto.DoctorResponse;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.Role;
import com.hospital.hospital_management.repository.DepartmentRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public DoctorResponse createDoctor(DoctorRequest request) {

        String licenseNumber = request.getLicenseNumber().trim();

        if (doctorRepository.existsByLicenseNumber(licenseNumber)) {
            throw new RuntimeException("Doctor license number already exists");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User account not found"));

        if (user.getRole() != Role.DOCTOR) {
            throw new RuntimeException(
                    "The selected user account does not have the DOCTOR role");
        }

        if (doctorRepository.findByUserId(user.getId()).isPresent()) {
            throw new RuntimeException(
                    "This user already has a doctor profile");
        }

        Department department = departmentRepository
                .findById(request.getDepartmentId())
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        if (!department.isActive()) {
            throw new RuntimeException(
                    "Cannot assign a doctor to an inactive department");
        }

        Doctor doctor = new Doctor();
        doctor.setLicenseNumber(licenseNumber);
        doctor.setSpecialization(request.getSpecialization().trim());
        doctor.setQualification(request.getQualification().trim());
        doctor.setYearsOfExperience(request.getYearsOfExperience());
        doctor.setUser(user);
        doctor.setDepartment(department);
        doctor.setActive(true);

        Doctor savedDoctor = doctorRepository.save(doctor);

        return convertToResponse(savedDoctor);
    }

    public List<DoctorResponse> getAllDoctors() {

        return doctorRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public DoctorResponse getDoctorById(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        return convertToResponse(doctor);
    }

    @Transactional
    public DoctorResponse updateDoctor(
            Long id, DoctorRequest request) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        if (!doctor.getUser().getId().equals(request.getUserId())) {
            throw new RuntimeException(
                    "The doctor user account cannot be changed");
        }

        String licenseNumber = request.getLicenseNumber().trim();

        boolean licenseAlreadyExists = doctorRepository
                .findByLicenseNumber(licenseNumber)
                .filter(existing -> !existing.getId().equals(id))
                .isPresent();

        if (licenseAlreadyExists) {
            throw new RuntimeException(
                    "Another doctor already uses this license number");
        }

        Department department = departmentRepository
                .findById(request.getDepartmentId())
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        if (!department.isActive()) {
            throw new RuntimeException(
                    "Cannot assign a doctor to an inactive department");
        }

        doctor.setLicenseNumber(licenseNumber);
        doctor.setSpecialization(request.getSpecialization().trim());
        doctor.setQualification(request.getQualification().trim());
        doctor.setYearsOfExperience(request.getYearsOfExperience());
        doctor.setDepartment(department);

        Doctor updatedDoctor = doctorRepository.save(doctor);

        return convertToResponse(updatedDoctor);
    }

    @Transactional
    public void deactivateDoctor(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        doctor.setActive(false);

        doctorRepository.save(doctor);
    }

    private DoctorResponse convertToResponse(Doctor doctor) {

        return new DoctorResponse(
                doctor.getId(),
                doctor.getLicenseNumber(),
                doctor.getUser().getFirstName() + " "
                        + doctor.getUser().getLastName(),
                doctor.getUser().getEmail(),
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getYearsOfExperience(),
                doctor.getDepartment().getName(),
                doctor.isActive()
        );
    }
}
