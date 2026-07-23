package com.example.clinic_management.service;

import com.example.clinic_management.dto.AppointmentRequest;
import com.example.clinic_management.dto.AppointmentResponse;
import com.example.clinic_management.entity.Appointment;
import com.example.clinic_management.entity.Clinic;
import com.example.clinic_management.entity.Doctor;
import com.example.clinic_management.entity.Patient;
import com.example.clinic_management.enums.AppointmentStatus;
import com.example.clinic_management.exception.ResourceNotFoundException;
import com.example.clinic_management.repository.AppointmentRepository;
import com.example.clinic_management.repository.ClinicRepository;
import com.example.clinic_management.repository.DoctorRepository;
import com.example.clinic_management.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service

@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository ;
    private final ClinicRepository clinicRepository;
    private  final DoctorRepository doctorRepository;
    private  final PatientRepository patientRepository;
    public AppointmentService(
            AppointmentRepository appointmentRepository,
            ClinicRepository clinicRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.clinicRepository = clinicRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }
    public AppointmentResponse createAppointment(
            AppointmentRequest request
    ) {
        validateTimes(request);
        validateNotInPast(request);

        Clinic clinic = clinicRepository
                .findById(request.getClinicId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Clinic not found with ID: "
                                + request.getClinicId()
                ));

        Doctor doctor = doctorRepository
                .findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with ID: "
                                + request.getDoctorId()
                ));

        Patient patient = patientRepository
                .findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with ID: "
                                + request.getPatientId()
                ));

        // Vérifier que le patient appartient à cette clinique
        if (patient.getClinic().getId().equals(clinic.getId())) {
            boolean overlap =
                    appointmentRepository.existsOverlappingAppointment(
                            clinic.getId(),
                            doctor.getId(),
                            request.getAppointmentDate(),
                            request.getStartTime(),
                            request.getEndTime(),
                            AppointmentStatus.CANCELLED
                    );

            if (overlap) {
                throw new IllegalStateException(
                        "The doctor already has an appointment "
                                + "during this time slot."
                );
            }

            Appointment appointment = new Appointment();

            appointment.setClinic(clinic);
            appointment.setDoctor(doctor);
            appointment.setPatient(patient);
            appointment.setAppointmentDate(request.getAppointmentDate());
            appointment.setStartTime(request.getStartTime());
            appointment.setEndTime(request.getEndTime());
            appointment.setReason(request.getReason());
            appointment.setStatus(AppointmentStatus.PENDING);

            Appointment savedAppointment =
                    appointmentRepository.save(appointment);

            return toResponse(savedAppointment);
        } else {
            throw new IllegalArgumentException(
                    "The patient does not belong to this clinic."
            );
        }

    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = findAppointment(id);
        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getClinicAppointments(
            Long clinicId,
            Pageable pageable
    ) {
        return appointmentRepository
                .findByClinicId(clinicId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(
            Long doctorId,
            LocalDate date
    ) {
        return appointmentRepository
                .findByDoctorIdAndAppointmentDateOrderByStartTimeAsc(
                        doctorId,
                        date
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientAppointments(
            Long patientId
    ) {
        return appointmentRepository
                .findByPatientIdOrderByAppointmentDateDescStartTimeDesc(
                        patientId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }
    public AppointmentResponse confirmAppointment(Long id) {

        Appointment appointment = findAppointment(id);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException(
                    "A cancelled appointment cannot be confirmed."
            );
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "A completed appointment cannot be confirmed."
            );
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);

        return toResponse(
                appointmentRepository.save(appointment)
        );
    }
    public AppointmentResponse cancelAppointment(Long id) {
        Appointment appointment = findAppointment(id);

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "A completed appointment cannot be cancelled."
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        return toResponse(appointmentRepository.save(appointment));
    }

    public AppointmentResponse completeAppointment(
            Long id,
            String doctorNotes
    ) {
        Appointment appointment = findAppointment(id);

        if (appointment.getStatus()
                != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Only a confirmed appointment can be completed."
            );
        }

        appointment.setDoctorNotes(doctorNotes);
        appointment.setStatus(AppointmentStatus.COMPLETED);

        return toResponse(appointmentRepository.save(appointment));
    }

    private Appointment findAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found with ID: " + id
                ));
    }

    private void validateTimes(AppointmentRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time."
            );
        }
    }

    private void validateNotInPast(AppointmentRequest request) {
        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Appointment date cannot be in the past."
            );
        }
    }

    private AppointmentResponse toResponse(
            Appointment appointment
    ) {
        AppointmentResponse response = new AppointmentResponse();

        response.setId(appointment.getId());

        response.setClinicId(
                appointment.getClinic().getId()
        );

        response.setClinicName(
                appointment.getClinic().getName()
        );

        response.setDoctorId(
                appointment.getDoctor().getId()
        );

        response.setDoctorName(
                appointment.getDoctor().getUser().getFirstName()
                        + " "
                        + appointment.getDoctor().getUser().getLastName()
        );

        response.setPatientId(
                appointment.getPatient().getId()
        );

        response.setPatientName(
                appointment.getPatient().getUser().getFirstName()
                        + " "
                        + appointment.getPatient().getUser().getLastName()
        );

        response.setAppointmentDate(
                appointment.getAppointmentDate()
        );

        response.setStartTime(appointment.getStartTime());
        response.setEndTime(appointment.getEndTime());
        response.setReason(appointment.getReason());
        response.setStatus(appointment.getStatus());
        response.setDoctorNotes(appointment.getDoctorNotes());
        response.setCreatedAt(appointment.getCreatedAt());

        return response;
    }
    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientHistory(
            Long patientId
    ) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException(
                    "Patient not found with ID: " + patientId
            );
        }

        return appointmentRepository
                .findByPatientIdAndStatusOrderByAppointmentDateDescStartTimeDesc(
                        patientId,
                        AppointmentStatus.COMPLETED
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllDoctorAppointments(
            Long doctorId
    ) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException(
                    "Doctor not found with ID: " + doctorId
            );
        }

        return appointmentRepository
                .findByDoctorIdOrderByAppointmentDateAscStartTimeAsc(
                        doctorId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }
}