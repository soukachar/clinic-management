package com.example.clinic_management.dto;

import java.time.LocalDate;

public class ReceptionistResponse {

    private Long id;
    private Long userId;
    private String fullName;
    private Long clinicId;
    private String clinicName;
    private String employeeNumber;
    private LocalDate hireDate;

    public ReceptionistResponse() {
    }

    // Génère tous les getters et setters
}