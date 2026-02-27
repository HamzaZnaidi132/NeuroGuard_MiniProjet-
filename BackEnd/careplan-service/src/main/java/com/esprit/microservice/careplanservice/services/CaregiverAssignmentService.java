package com.esprit.microservice.careplanservice.services;

import com.esprit.microservice.careplanservice.dto.ApiResponse;
import com.esprit.microservice.careplanservice.dto.UserDto;
import com.esprit.microservice.careplanservice.entities.CaregiverAssignment;
import com.esprit.microservice.careplanservice.exceptions.ResourceNotFoundException;
import com.esprit.microservice.careplanservice.feign.UserServiceClient;
import com.esprit.microservice.careplanservice.repositories.CaregiverAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CaregiverAssignmentService {

    private final CaregiverAssignmentRepository repository;
    private final UserServiceClient userClient;

    // Check if a caregiver is assigned to a patient
    public boolean isCaregiverAssignedToPatient(String caregiverId, String patientId) {
        return repository.existsByCaregiverIdAndPatientId(caregiverId, patientId);
    }

    // Get all patient IDs assigned to a caregiver
    public List<String> getPatientIdsByCaregiver(String caregiverId) {
        return repository.findByCaregiverId(caregiverId)
                .stream()
                .map(CaregiverAssignment::getPatientId)
                .collect(Collectors.toList());
    }

    // Assign a caregiver to a patient (with validation)
    @Transactional
    public void assignCaregiverToPatient(String caregiverId, String patientId) {
        // Validate that both users exist and have correct roles
        validateUserRole(caregiverId, "CAREGIVER");
        validateUserRole(patientId, "PATIENT");

        if (!repository.existsByCaregiverIdAndPatientId(caregiverId, patientId)) {
            CaregiverAssignment ca = new CaregiverAssignment();
            ca.setCaregiverId(caregiverId);
            ca.setPatientId(patientId);
            repository.save(ca);
        }
    }

    // Unassign a caregiver from a patient
    @Transactional
    public void unassignCaregiverFromPatient(String caregiverId, String patientId) {
        repository.deleteByCaregiverIdAndPatientId(caregiverId, patientId);
    }

    // Helper to validate user existence and role
    private void validateUserRole(String userId, String expectedRole) {
        ApiResponse<UserDto> response = userClient.getUserById(userId);
        if (!response.isSuccess() || response.getData() == null) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        UserDto user = response.getData();
        if (!expectedRole.equalsIgnoreCase(user.getRole())) {
            throw new ResourceNotFoundException("User " + userId + " is not a " + expectedRole);
        }
    }
}