package com.example.clinic_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ReceptionistRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long clinicId;

    @NotBlank
    private String employeeNumber;

    private LocalDate hireDate;

    public ReceptionistRequest() {
    }

    // Génère tous les getters et setters
}