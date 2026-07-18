package com.example.clinic_management.entity;

import com.example.clinic_management.enums.ClinicRole;
import com.example.clinic_management.enums.MemberShipStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "clinic_memberships",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_clinic_role",
                        columnNames = {"user_id", "clinic_id", "role"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClinicMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClinicRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberShipStatus status = MemberShipStatus.PENDING;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    @PrePersist
    public void beforeInsert() {
        joinedAt = LocalDateTime.now();
    }
}