package com.esprit.microservice.careplanservice.repositories;

import com.esprit.microservice.careplanservice.entities.CaregiverAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CaregiverAssignmentRepository extends JpaRepository<CaregiverAssignment, Long> {
    List<CaregiverAssignment> findByCaregiverId(String caregiverId);
    boolean existsByCaregiverIdAndPatientId(String caregiverId, String patientId);
    void deleteByCaregiverIdAndPatientId(String caregiverId, String patientId);
}