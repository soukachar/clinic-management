package com.example.clinic_management.dto;

import com.example.clinic_management.enums.AppointmentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Builder
public class AppointmentResponse {

    private Long id;

    private Long clinicId;
    private String clinicName;

    private Long doctorId;
    private String doctorName;

    private Long patientId;
    private String patientName;

    private LocalDate appointmentDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private String reason;
    private AppointmentStatus status;
    private String doctorNotes;
    private LocalDateTime createdAt;
}