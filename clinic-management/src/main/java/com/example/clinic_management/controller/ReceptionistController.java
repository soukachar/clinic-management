package com.example.clinic_management.controller;

import com.example.clinic_management.dto.ReceptionistRequest;
import com.example.clinic_management.dto.ReceptionistResponse;
import com.example.clinic_management.service.ReceptionistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/receptionists")
@CrossOrigin(origins = "http://localhost:4200")
public class ReceptionistController {

    private final ReceptionistService receptionistService;

    public ReceptionistController(
            ReceptionistService receptionistService
    ) {
        this.receptionistService = receptionistService;
    }

    @PostMapping
    public ResponseEntity<ReceptionistResponse> createReceptionist(
            @Valid @RequestBody ReceptionistRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        receptionistService.createReceptionist(request)
                );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReceptionistResponse> getReceptionist(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                receptionistService.getReceptionistById(id)
        );
    }

    @GetMapping("/clinic/{clinicId}")
    public ResponseEntity<List<ReceptionistResponse>>
    getReceptionistsByClinic(
            @PathVariable Long clinicId
    ) {
        return ResponseEntity.ok(
                receptionistService
                        .getReceptionistsByClinic(clinicId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReceptionistResponse> updateReceptionist(
            @PathVariable Long id,
            @Valid @RequestBody ReceptionistRequest request
    ) {
        return ResponseEntity.ok(
                receptionistService
                        .updateReceptionist(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReceptionist(
            @PathVariable Long id
    ) {
        receptionistService.deleteReceptionist(id);
        return ResponseEntity.noContent().build();
    }
}