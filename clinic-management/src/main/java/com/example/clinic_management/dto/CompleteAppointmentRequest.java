package com.example.clinic_management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompleteAppointmentRequest {

    @NotBlank(message = "Doctor notes are required")
    private String doctorNotes;
}