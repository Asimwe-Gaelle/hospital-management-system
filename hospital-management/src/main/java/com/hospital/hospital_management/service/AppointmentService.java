package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.AppointmentRequest;
import com.hospital.hospital_management.dto.AppointmentResponse;
import com.hospital.hospital_management.entity.Appointment;
import com.hospital.hospital_management.entity.Doctor;
import com.hospital.hospital_management.entity.Patient;
import com.hospital.hospital_management.entity.User;
import com.hospital.hospital_management.enums.AppointmentStatus;
import com.hospital.hospital_management.enums.Role;
import com.hospital.hospital_management.repository.AppointmentRepository;
import com.hospital.hospital_management.repository.DoctorRepository;
import com.hospital.hospital_management.repository.PatientRepository;
import com.hospital.hospital_management.repository.UserRepository;
import com.hospital.hospital_management.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {

        User user = getCurrentUser();

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Patient profile not found"
                ));

        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new RuntimeException(
                        "Doctor not found"
                ));

        if (!doctor.isActive()) {
            throw new RuntimeException("Doctor is not available");
        }

        boolean alreadyBooked =
                appointmentRepository
                        .existsByDoctorIdAndAppointmentDateTimeAndStatusNotIn(
                                doctor.getId(),
                                request.appointmentDateTime(),
                                List.of(
                                        AppointmentStatus.CANCELLED,
                                        AppointmentStatus.REJECTED
                                )
                        );

        if (alreadyBooked) {
            throw new RuntimeException(
                    "Doctor already has an appointment at this time"
            );
        }

        Appointment appointment = new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(
                request.appointmentDateTime()
        );
        appointment.setReason(request.reason());
        appointment.setStatus(AppointmentStatus.PENDING);

        Appointment savedAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(savedAppointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments() {

        User user = getCurrentUser();

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Patient profile not found"
                ));

        return appointmentRepository
                .findByPatientIdOrderByAppointmentDateTimeDesc(
                        patient.getId()
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyDoctorAppointments() {

        User user = getCurrentUser();

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Doctor profile not found"
                ));

        return appointmentRepository
                .findByDoctorIdOrderByAppointmentDateTimeDesc(
                        doctor.getId()
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {

        return appointmentRepository
                .findAllByOrderByAppointmentDateTimeDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public AppointmentResponse updateAppointmentStatus(
            Long appointmentId,
            AppointmentStatus status
    ) {

        User user = getCurrentUser();

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new RuntimeException(
                        "Appointment not found"
                ));

        if (user.getRole() == Role.DOCTOR) {

            Doctor doctor = doctorRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Doctor profile not found"
                    ));

            if (!appointment.getDoctor().getId().equals(doctor.getId())) {
                throw new RuntimeException(
                        "You cannot manage another doctor's appointment"
                );
            }

            if (status == AppointmentStatus.CANCELLED) {
                throw new RuntimeException(
                        "Doctors cannot cancel appointments through this operation"
                );
            }
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.REJECTED
                || appointment.getStatus() == AppointmentStatus.COMPLETED) {

            throw new RuntimeException(
                    "This appointment can no longer be updated"
            );
        }

        appointment.setStatus(status);

        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(updatedAppointment);
    }

    @Transactional
    public AppointmentResponse cancelAppointment(Long appointmentId) {

        User user = getCurrentUser();

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new RuntimeException(
                        "Appointment not found"
                ));

        if (user.getRole() == Role.PATIENT) {

            Patient patient = patientRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Patient profile not found"
                    ));

            if (!appointment.getPatient().getId().equals(patient.getId())) {
                throw new RuntimeException(
                        "You cannot cancel another patient's appointment"
                );
            }
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.REJECTED
                || appointment.getStatus() == AppointmentStatus.COMPLETED) {

            throw new RuntimeException(
                    "This appointment cannot be cancelled"
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        Appointment cancelledAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(cancelledAppointment);
    }

    private User getCurrentUser() {

        CustomUserDetails userDetails =
                (CustomUserDetails) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException(
                        "Authenticated user not found"
                ));
    }

    private AppointmentResponse convertToResponse(
            Appointment appointment
    ) {

        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();

        return new AppointmentResponse(
                appointment.getId(),
                patient.getPatientNumber(),
                patient.getUser().getFullName(),
                doctor.getUser().getFullName(),
                doctor.getSpecialization(),
                doctor.getDepartment().getName(),
                appointment.getAppointmentDateTime(),
                appointment.getReason(),
                appointment.getStatus(),
                appointment.getCreatedAt()
        );
    }
}
