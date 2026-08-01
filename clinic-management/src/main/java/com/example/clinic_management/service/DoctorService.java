package com.example.clinic_management.service;

import com.example.clinic_management.dto.DoctorRequest;
import com.example.clinic_management.dto.DoctorResponse;
import com.example.clinic_management.entity.Clinic;
import com.example.clinic_management.entity.Doctor;
import com.example.clinic_management.entity.User;
import com.example.clinic_management.exception.ResourceNotFoundException;
import com.example.clinic_management.repository.ClinicRepository;
import com.example.clinic_management.repository.DoctorRepository;
import com.example.clinic_management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;

    public DoctorService(
            DoctorRepository doctorRepository,
            UserRepository userRepository,
            ClinicRepository clinicRepository
    ) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.clinicRepository = clinicRepository;
    }

    public DoctorResponse createDoctor(DoctorRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + request.getUserId()
                ));

        Clinic clinic = clinicRepository.findById(request.getClinicId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Clinic not found with ID: " + request.getClinicId()
                ));

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setClinic(clinic);
        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setBiography(request.getBiography());
        doctor.setConsultationFee(request.getConsultationFee());

        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long id) {
        return toResponse(findDoctor(id));
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> getDoctorsByClinic(Long clinicId) {
        return doctorRepository.findByClinicId(clinicId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DoctorResponse updateDoctor(
            Long id,
            DoctorRequest request
    ) {
        Doctor doctor = findDoctor(id);

        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setBiography(request.getBiography());
        doctor.setConsultationFee(request.getConsultationFee());

        return toResponse(doctorRepository.save(doctor));
    }

    public void deleteDoctor(Long id) {
        Doctor doctor = findDoctor(id);
        doctorRepository.delete(doctor);
    }

    private Doctor findDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with ID: " + id
                ));
    }

    private DoctorResponse toResponse(Doctor doctor) {
        DoctorResponse response = new DoctorResponse();

        response.setId(doctor.getId());
        response.setUserId(doctor.getUser().getId());

        response.setFullName(
                doctor.getUser().getFirstName()
                        + " "
                        + doctor.getUser().getLastName()
        );

        response.setClinicId(doctor.getClinic().getId());
        response.setClinicName(doctor.getClinic().getName());
        response.setLicenseNumber(doctor.getLicenseNumber());
        response.setSpecialization(doctor.getSpecialization());
        response.setBiography(doctor.getBiography());
        response.setConsultationFee(doctor.getConsultationFee());

        return response;
    }
}