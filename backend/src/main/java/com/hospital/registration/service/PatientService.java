package com.hospital.registration.service;

import com.hospital.registration.dto.PatientRequest;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.PatientRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public List<Patient> findAll(String keyword) {
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            return patientRepository.findByNameContainingIgnoreCaseOrPhoneContainingOrderByCreatedAtDesc(value, value);
        }
        return patientRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public Patient get(Long id) {
        return getById(id);
    }

    @Transactional
    public Patient create(PatientRequest request) {
        ensureUnique(request, null);
        Patient patient = new Patient();
        fill(patient, request);
        return patientRepository.save(patient);
    }

    @Transactional
    public Patient update(Long id, PatientRequest request) {
        Patient patient = getById(id);
        ensureUnique(request, id);
        fill(patient, request);
        return patientRepository.save(patient);
    }

    @Transactional
    public void delete(Long id) {
        patientRepository.delete(getById(id));
    }

    private Patient getById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
    }

    private void ensureUnique(PatientRequest request, Long id) {
        boolean phoneExists = id == null
                ? patientRepository.existsByPhone(request.phone())
                : patientRepository.existsByPhoneAndIdNot(request.phone(), id);
        if (phoneExists) {
            throw new BusinessException("Patient phone already exists");
        }
        if (StringUtils.hasText(request.idCard())) {
            boolean idCardExists = id == null
                    ? patientRepository.existsByIdCard(request.idCard())
                    : patientRepository.existsByIdCardAndIdNot(request.idCard(), id);
            if (idCardExists) {
                throw new BusinessException("Patient id card already exists");
            }
        }
    }

    private void fill(Patient patient, PatientRequest request) {
        patient.setName(request.name());
        patient.setGender(request.gender());
        patient.setPhone(request.phone());
        patient.setIdCard(StringUtils.hasText(request.idCard()) ? request.idCard() : null);
        patient.setBirthday(request.birthday());
        patient.setAddress(request.address());
    }
}
