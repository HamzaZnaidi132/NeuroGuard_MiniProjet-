package com.esprit.microservice.careplanservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "caregiver_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CaregiverAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 24)
    private String caregiverId;

    @Column(nullable = false, length = 24)
    private String patientId;
}