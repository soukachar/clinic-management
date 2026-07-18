package com.example.clinic_management.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "insurance_providers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsuranceProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "registration_number", unique = true)
    private String registrationNumber;

    private String phone;
    private String email;
    private String address;

    @Column(nullable = false)
    private Boolean active = true;
}