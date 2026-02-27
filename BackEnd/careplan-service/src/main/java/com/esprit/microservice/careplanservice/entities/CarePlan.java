package com.esprit.microservice.careplanservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "care_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 24)   // accommodate MongoDB ObjectId
    private String patientId;

    @Column(nullable = false, length = 24)
    private String providerId;

    @Column(columnDefinition = "TEXT")
    private String nutritionPlan;

    @Column(columnDefinition = "TEXT")
    private String sleepPlan;

    @Column(columnDefinition = "TEXT")
    private String activityPlan;

    @Column(columnDefinition = "TEXT")
    private String medicationPlan;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}