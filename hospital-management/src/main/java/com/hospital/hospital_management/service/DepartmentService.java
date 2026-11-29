package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.DepartmentRequest;
import com.hospital.hospital_management.dto.DepartmentResponse;
import com.hospital.hospital_management.entity.Department;
import com.hospital.hospital_management.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentResponse createDepartment(DepartmentRequest request) {

        String departmentName = request.getName().trim();

        if (departmentRepository.existsByName(departmentName)) {
            throw new RuntimeException("Department already exists");
        }

        Department department = Department.builder()
                .name(departmentName)
                .description(request.getDescription())
                .active(true)
                .build();

        Department savedDepartment = departmentRepository.save(department);

        return convertToResponse(savedDepartment);
        }


    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // 3. Get department by ID
    public DepartmentResponse getDepartmentById(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        return convertToResponse(department);
    }

    // 4. Update a department
    public DepartmentResponse updateDepartment(
            Long id, DepartmentRequest request) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        String departmentName = request.getName().trim();

        boolean nameAlreadyExists = departmentRepository
                .findByName(departmentName)
                .filter(existing -> !existing.getId().equals(id))
                .isPresent();

        if (nameAlreadyExists) {
            throw new RuntimeException("Another department already uses this name");
        }

        department.setName(departmentName);
        department.setDescription(request.getDescription());

        Department updatedDepartment = departmentRepository.save(department);

        return convertToResponse(updatedDepartment);
    }

    // 5. Deactivate a department
    @Transactional
    public void deactivateDepartment(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        department.setActive(false);

        departmentRepository.save(department);
    }

    // Convert Department entity into DepartmentResponse
    private DepartmentResponse convertToResponse(Department department) {

        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                department.isActive()
        );
    }

}
