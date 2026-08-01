package com.example.clinic_management.service;

import com.example.clinic_management.dto.ReceptionistRequest;
import com.example.clinic_management.dto.ReceptionistResponse;
import com.example.clinic_management.entity.Clinic;
import com.example.clinic_management.entity.Receptionist;
import com.example.clinic_management.entity.User;
import com.example.clinic_management.exception.ResourceNotFoundException;
import com.example.clinic_management.repository.ClinicRepository;
import com.example.clinic_management.repository.ReceptionistRepository;
import com.example.clinic_management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReceptionistService {

    private final ReceptionistRepository receptionistRepository;
    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;

    public ReceptionistService(
            ReceptionistRepository receptionistRepository,
            UserRepository userRepository,
            ClinicRepository clinicRepository
    ) {
        this.receptionistRepository = receptionistRepository;
        this.userRepository = userRepository;
        this.clinicRepository = clinicRepository;
    }

    public ReceptionistResponse createReceptionist(
            ReceptionistRequest request
    ) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + request.getUserId()
                ));

        Clinic clinic = clinicRepository.findById(request.getClinicId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Clinic not found with ID: " + request.getClinicId()
                ));

        Receptionist receptionist = new Receptionist();
        receptionist.setUser(user);
        receptionist.setClinic(clinic);
        receptionist.setEmployeeNumber(request.getEmployeeNumber());
        receptionist.setHireDate(request.getHireDate());

        return toResponse(
                receptionistRepository.save(receptionist)
        );
    }

    @Transactional(readOnly = true)
    public ReceptionistResponse getReceptionistById(Long id) {
        return toResponse(findReceptionist(id));
    }

    @Transactional(readOnly = true)
    public List<ReceptionistResponse> getReceptionistsByClinic(
            Long clinicId
    ) {
        return receptionistRepository.findByClinicId(clinicId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ReceptionistResponse updateReceptionist(
            Long id,
            ReceptionistRequest request
    ) {
        Receptionist receptionist = findReceptionist(id);

        receptionist.setEmployeeNumber(request.getEmployeeNumber());
        receptionist.setHireDate(request.getHireDate());

        return toResponse(
                receptionistRepository.save(receptionist)
        );
    }

    public void deleteReceptionist(Long id) {
        receptionistRepository.delete(findReceptionist(id));
    }

    private Receptionist findReceptionist(Long id) {
        return receptionistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Receptionist not found with ID: " + id
                ));
    }

    private ReceptionistResponse toResponse(
            Receptionist receptionist
    ) {
        ReceptionistResponse response =
                new ReceptionistResponse();

        response.setId(receptionist.getId());
        response.setUserId(receptionist.getUser().getId());

        response.setFullName(
                receptionist.getUser().getFirstName()
                        + " "
                        + receptionist.getUser().getLastName()
        );

        response.setClinicId(receptionist.getClinic().getId());
        response.setClinicName(
                receptionist.getClinic().getName()
        );

        response.setEmployeeNumber(
                receptionist.getEmployeeNumber()
        );

        response.setHireDate(receptionist.getHireDate());

        return response;
    }
}