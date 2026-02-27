package com.esprit.microservice.careplanservice.controllers;

import com.esprit.microservice.careplanservice.dto.CarePlanRequest;
import com.esprit.microservice.careplanservice.dto.CarePlanResponse;
import com.esprit.microservice.careplanservice.services.CarePlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/care-plans")
@RequiredArgsConstructor
public class CarePlanController {

    private final CarePlanService carePlanService;

    @PostMapping
    public ResponseEntity<CarePlanResponse> createCarePlan(@Valid @RequestBody CarePlanRequest request) {
        CarePlanResponse response = carePlanService.createCarePlan(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarePlanResponse> updateCarePlan(@PathVariable Long id,
                                                           @Valid @RequestBody CarePlanRequest request) {
        CarePlanResponse response = carePlanService.updateCarePlan(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCarePlan(@PathVariable Long id) {
        carePlanService.deleteCarePlan(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarePlanResponse> getCarePlanById(@PathVariable Long id) {
        CarePlanResponse response = carePlanService.getCarePlanById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CarePlanResponse>> getCarePlansByPatient(@RequestParam String patientId) {
        List<CarePlanResponse> responses = carePlanService.getCarePlansByPatient(patientId);
        return ResponseEntity.ok(responses);
    }
}