package com.example.clinic_management.controller;

import com.example.clinic_management.dto.AppointmentRequest;
import com.example.clinic_management.dto.AppointmentResponse;
import com.example.clinic_management.dto.CompleteAppointmentRequest;
import com.example.clinic_management.entity.Appointment;
import com.example.clinic_management.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:4200")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(
            AppointmentService appointmentService
    ) {
        this.appointmentService = appointmentService;
    }   // endpoints...


    @PostMapping
    public ResponseEntity<AppointmentResponse> createAppointment(
            @Valid @RequestBody AppointmentRequest request
    ) {
        AppointmentResponse response =
                appointmentService.createAppointment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointment(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                appointmentService.getAppointmentById(id)
        );
    }
    @GetMapping("/patient/{patientId}/history")
    public ResponseEntity<List<AppointmentResponse>> getPatientHistory(
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(
                appointmentService.getPatientHistory(patientId)
        );
    }
    @GetMapping("/doctor/{doctorId}/all")
    public ResponseEntity<List<AppointmentResponse>>
    getAllDoctorAppointments(
            @PathVariable Long doctorId
    ) {
        return ResponseEntity.ok(
                appointmentService.getAllDoctorAppointments(doctorId)
        );
    }
    @GetMapping("/clinic/{clinicId}")
    public ResponseEntity<Page<AppointmentResponse>>
    getClinicAppointments(
            @PathVariable Long clinicId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                appointmentService.getClinicAppointments(
                        clinicId,
                        pageable
                )
        );
    }
    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(
                appointmentService.getAllAppointments()
        );
    }
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponse>>
    getDoctorAppointments(
            @PathVariable Long doctorId,
            @RequestParam LocalDate date
    ) {
        return ResponseEntity.ok(
                appointmentService.getDoctorAppointments(
                        doctorId,
                        date
                )
        );
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponse>>
    getPatientAppointments(
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(
                appointmentService.getPatientAppointments(patientId)
        );
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<AppointmentResponse> confirmAppointment(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                appointmentService.confirmAppointment(id)
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                appointmentService.cancelAppointment(id)
        );
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> completeAppointment(
            @PathVariable Long id,
            @Valid @RequestBody
            CompleteAppointmentRequest request
    ) {
        return ResponseEntity.ok(
                appointmentService.completeAppointment(
                        id,
                        request.getDoctorNotes()
                )
        );
    }

}