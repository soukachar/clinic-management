package com.example.clinic_management.dto;

import jakarta.validation.constraints.NotBlank;

public class CompleteAppointmentRequest {

    @NotBlank(message = "Doctor notes are required")
    private String doctorNotes;

    public CompleteAppointmentRequest() {
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }
}