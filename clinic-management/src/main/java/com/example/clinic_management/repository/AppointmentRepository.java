package com.example.clinic_management.repository;


import com.example.clinic_management.entity.Appointment;
import java.util.List;
import com.example.clinic_management.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    // Rendez-vous d’une clinique
    Page<Appointment> findByClinicId(
            Long clinicId,
            Pageable pageable
    );



    // Rendez-vous d’un patient
    List<Appointment> findByPatientIdOrderByAppointmentDateDescStartTimeDesc(
            Long patientId
    );

    // Rendez-vous d’un médecin pour une date
    List<Appointment> findByDoctorIdAndAppointmentDateOrderByStartTimeAsc(
            Long doctorId,
            LocalDate appointmentDate
    );

    // Rendez-vous selon leur statut
    List<Appointment> findByClinicIdAndStatus(
            Long clinicId,
            AppointmentStatus status
    );
    List<Appointment>
    findByPatientIdAndStatusOrderByAppointmentDateDescStartTimeDesc(
            Long patientId,
            AppointmentStatus status
    );

    List<Appointment>
    findByDoctorIdOrderByAppointmentDateAscStartTimeAsc(
            Long doctorId
    );

    // Vérifier le chevauchement des rendez-vous
    @Query("""
        SELECT COUNT(a) > 0
        FROM Appointment a
        WHERE a.clinic.id = :clinicId
          AND a.doctor.id = :doctorId
          AND a.appointmentDate = :appointmentDate
          AND a.status <> :cancelledStatus
          AND a.startTime < :endTime
          AND a.endTime > :startTime
    """)
    boolean existsOverlappingAppointment(
            @Param("clinicId") Long clinicId,
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("cancelledStatus") AppointmentStatus cancelledStatus
    );

}