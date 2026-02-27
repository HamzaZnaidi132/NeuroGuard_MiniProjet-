package com.esprit.microservice.careplanservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CarePlanRequest {
    @NotNull(message = "Patient ID is required")
    @NotBlank(message = "Patient ID must not be blank")
    private String patientId;

    private String nutritionPlan;
    private String sleepPlan;
    private String activityPlan;
    private String medicationPlan;
}