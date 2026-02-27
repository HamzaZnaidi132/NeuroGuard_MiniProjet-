package com.esprit.microservice.careplanservice.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CarePlanResponse {
    private Long id;
    private String patientId;
    private String patientName;
    private String providerId;
    private String providerName;
    private String nutritionPlan;
    private String sleepPlan;
    private String activityPlan;
    private String medicationPlan;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}