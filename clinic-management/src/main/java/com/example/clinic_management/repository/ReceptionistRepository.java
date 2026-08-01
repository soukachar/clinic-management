package com.example.clinic_management.repository;

import com.example.clinic_management.entity.Receptionist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceptionistRepository
        extends JpaRepository<Receptionist, Long> {

    // Afficher les réceptionnistes d’une clinique
    List<Receptionist> findByClinicId(Long clinicId);

    // Rechercher par numéro d’employé
    Optional<Receptionist> findByEmployeeNumber(
            String employeeNumber
    );

    // Vérifier si le numéro d’employé existe
    boolean existsByEmployeeNumber(
            String employeeNumber
    );

    // Vérifier si un utilisateur possède déjà
    // un profil réceptionniste
    boolean existsByUserId(Long userId);
}