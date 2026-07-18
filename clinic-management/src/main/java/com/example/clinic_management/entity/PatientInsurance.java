package com.example.clinic_management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "patient_insurances",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_provider_policy",
                        columnNames = {"provider_id", "policy_number"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientInsurance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private InsuranceProvider provider;

    @Column(name = "policy_number", nullable = false)
    private String policyNumber;

    @Column(name = "membership_number")
    private String membershipNumber;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "coverage_rate", precision = 5, scale = 2)
    private BigDecimal coverageRate;

    @Column(nullable = false)
    private Boolean active = true;
}