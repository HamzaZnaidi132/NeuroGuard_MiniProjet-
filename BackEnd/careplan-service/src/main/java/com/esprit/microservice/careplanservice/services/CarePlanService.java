package com.esprit.microservice.careplanservice.services;

import com.esprit.microservice.careplanservice.dto.ApiResponse;
import com.esprit.microservice.careplanservice.dto.CarePlanRequest;
import com.esprit.microservice.careplanservice.dto.CarePlanResponse;
import com.esprit.microservice.careplanservice.dto.UserDto;
import com.esprit.microservice.careplanservice.entities.CarePlan;
import com.esprit.microservice.careplanservice.exceptions.ResourceNotFoundException;
import com.esprit.microservice.careplanservice.exceptions.UnauthorizedException;
import com.esprit.microservice.careplanservice.feign.UserServiceClient;
import com.esprit.microservice.careplanservice.repositories.CarePlanRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarePlanService {

    private final CarePlanRepository carePlanRepository;
    private final UserServiceClient userServiceClient;
    private final CaregiverAssignmentService assignmentService; // new local service

    // Get current user ID from SecurityContext (stored as String)
    private String getCurrentUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getDetails();
    }

    // Get current user role
    private String getCurrentUserRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .findFirst()
                .map(auth -> auth.getAuthority().replace("ROLE_", ""))
                .orElseThrow(() -> new RuntimeException("No role found"));
    }

    // Validate that a user with given ID exists and has role PATIENT
    private void validatePatient(String patientId) {
        try {
            ApiResponse<UserDto> response = userServiceClient.getUserById(patientId);
            if (!response.isSuccess() || response.getData() == null) {
                throw new ResourceNotFoundException("Patient not found with id: " + patientId);
            }
            UserDto patient = response.getData();
            if (!"PATIENT".equals(patient.getRole())) {
                throw new ResourceNotFoundException("User " + patientId + " is not a patient");
            }
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Patient not found with id: " + patientId);
        } catch (FeignException e) {
            // Log the error and throw a generic exception or rethrow as is
            throw new RuntimeException("Error calling user service for patient " + patientId, e);
        }
    }

    // Convert CarePlan entity to Response DTO, fetching names from user-service
    private CarePlanResponse mapToResponse(CarePlan carePlan) {
        String patientName = null;
        String providerName = null;

        try {
            ApiResponse<UserDto> patientResp = userServiceClient.getUserById(carePlan.getPatientId());
            if (patientResp.isSuccess() && patientResp.getData() != null) {
                UserDto patient = patientResp.getData();
                patientName = patient.getFirstName() + " " + patient.getLastName();
            }
        } catch (Exception e) {
            // log error and leave patientName null
        }

        try {
            ApiResponse<UserDto> providerResp = userServiceClient.getUserById(carePlan.getProviderId());
            if (providerResp.isSuccess() && providerResp.getData() != null) {
                UserDto provider = providerResp.getData();
                providerName = provider.getFirstName() + " " + provider.getLastName();
            }
        } catch (Exception e) {
            // log error
        }

        return CarePlanResponse.builder()
                .id(carePlan.getId())
                .patientId(carePlan.getPatientId())
                .patientName(patientName)
                .providerId(carePlan.getProviderId())
                .providerName(providerName)
                .nutritionPlan(carePlan.getNutritionPlan())
                .sleepPlan(carePlan.getSleepPlan())
                .activityPlan(carePlan.getActivityPlan())
                .medicationPlan(carePlan.getMedicationPlan())
                .createdAt(carePlan.getCreatedAt())
                .updatedAt(carePlan.getUpdatedAt())
                .build();
    }

    // Create a new care plan (only PROVIDER)
    @PreAuthorize("hasRole('PROVIDER')")
    @Transactional
    public CarePlanResponse createCarePlan(CarePlanRequest request) {
        String providerId = getCurrentUserId();
        validatePatient(request.getPatientId());

        CarePlan carePlan = new CarePlan();
        carePlan.setPatientId(request.getPatientId());
        carePlan.setProviderId(providerId);
        carePlan.setNutritionPlan(request.getNutritionPlan());
        carePlan.setSleepPlan(request.getSleepPlan());
        carePlan.setActivityPlan(request.getActivityPlan());
        carePlan.setMedicationPlan(request.getMedicationPlan());

        CarePlan saved = carePlanRepository.save(carePlan);
        return mapToResponse(saved);
    }

    // Update a care plan (only the creating PROVIDER)
    @PreAuthorize("hasRole('PROVIDER')")
    @Transactional
    public CarePlanResponse updateCarePlan(Long id, CarePlanRequest request) {
        CarePlan carePlan = carePlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Care plan not found with id: " + id));

        String providerId = getCurrentUserId();
        if (!carePlan.getProviderId().equals(providerId)) {
            throw new UnauthorizedException("You are not the creator of this care plan");
        }

        // If patientId is being changed, validate the new patient
        if (!carePlan.getPatientId().equals(request.getPatientId())) {
            validatePatient(request.getPatientId());
            carePlan.setPatientId(request.getPatientId());
        }

        carePlan.setNutritionPlan(request.getNutritionPlan());
        carePlan.setSleepPlan(request.getSleepPlan());
        carePlan.setActivityPlan(request.getActivityPlan());
        carePlan.setMedicationPlan(request.getMedicationPlan());

        CarePlan updated = carePlanRepository.save(carePlan);
        return mapToResponse(updated);
    }

    // Delete a care plan (only the creating PROVIDER)
    @PreAuthorize("hasRole('PROVIDER')")
    @Transactional
    public void deleteCarePlan(Long id) {
        CarePlan carePlan = carePlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Care plan not found with id: " + id));
        String providerId = getCurrentUserId();
        if (!carePlan.getProviderId().equals(providerId)) {
            throw new UnauthorizedException("You are not the creator of this care plan");
        }
        carePlanRepository.delete(carePlan);
    }

    // Get a care plan by ID (with role-based access)
    @PreAuthorize("isAuthenticated()")
    public CarePlanResponse getCarePlanById(Long id) {
        CarePlan carePlan = carePlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Care plan not found with id: " + id));

        String userId = getCurrentUserId();
        String role = getCurrentUserRole();

        if ("PROVIDER".equals(role)) {
            // provider can view any plan (could be restricted later)
            return mapToResponse(carePlan);
        } else if ("PATIENT".equals(role)) {
            if (!carePlan.getPatientId().equals(userId)) {
                throw new UnauthorizedException("You can only view your own care plans");
            }
            return mapToResponse(carePlan);
        } else if ("CAREGIVER".equals(role)) {
            boolean assigned = assignmentService.isCaregiverAssignedToPatient(userId, carePlan.getPatientId());
            if (!assigned) {
                throw new UnauthorizedException("You are not assigned to this patient");
            }
            return mapToResponse(carePlan);
        } else {
            throw new UnauthorizedException("Access denied");
        }
    }

    // List all care plans for a given patient (with access control)
    @PreAuthorize("isAuthenticated()")
    public List<CarePlanResponse> getCarePlansByPatient(String patientId) {
        // Validate patient existence
        validatePatient(patientId);

        String userId = getCurrentUserId();
        String role = getCurrentUserRole();

        if ("PATIENT".equals(role) && !userId.equals(patientId)) {
            throw new UnauthorizedException("You can only access your own care plans");
        }
        if ("CAREGIVER".equals(role)) {
            boolean assigned = assignmentService.isCaregiverAssignedToPatient(userId, patientId);
            if (!assigned) {
                throw new UnauthorizedException("You are not assigned to this patient");
            }
        }
        // PROVIDER can access any patient's plans

        List<CarePlan> carePlans = carePlanRepository.findByPatientId(patientId);
        return carePlans.stream().map(this::mapToResponse).collect(Collectors.toList());
    }
}