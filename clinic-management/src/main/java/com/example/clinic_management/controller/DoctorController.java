package com.example.clinic_management.controller;

import com.example.clinic_management.dto.DoctorRequest;
import com.example.clinic_management.dto.DoctorResponse;
import com.example.clinic_management.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "http://localhost:4200")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping
    public ResponseEntity<DoctorResponse> createDoctor(
            @Valid @RequestBody DoctorRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(doctorService.createDoctor(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getDoctor(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                doctorService.getDoctorById(id)
        );
    }

    @GetMapping("/clinic/{clinicId}")
    public ResponseEntity<List<DoctorResponse>> getDoctorsByClinic(
            @PathVariable Long clinicId
    ) {
        return ResponseEntity.ok(
                doctorService.getDoctorsByClinic(clinicId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable Long id,
            @Valid @RequestBody DoctorRequest request
    ) {
        return ResponseEntity.ok(
                doctorService.updateDoctor(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(
            @PathVariable Long id
    ) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }
}