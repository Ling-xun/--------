package com.hospital.registration.service;

import com.hospital.registration.dto.PatientRequest;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.PatientRepository;
import com.hospital.registration.security.PasswordHasher;
import com.hospital.registration.util.PhoneNumbers;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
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
            String value = PhoneNumbers.normalizeSearchText(keyword);
            return patientRepository.findByNameContainingIgnoreCaseOrPhoneContainingOrderByCreatedAtDesc(value, value);
        }
        return patientRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public Page<Patient> findPage(String keyword, Pageable pageable) {
        Specification<Patient> spec = (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(keyword)) {
                return criteriaBuilder.conjunction();
            }
            String value = "%" + PhoneNumbers.normalizeSearchText(keyword) + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(root.get("name"), value),
                    criteriaBuilder.like(root.get("phone"), value)
            );
        };
        return patientRepository.findAll(spec, pageable);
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
        String phone = PhoneNumbers.normalizeRequired(request.phone());
        boolean phoneExists = id == null
                ? patientRepository.existsByPhone(phone)
                : patientRepository.existsByPhoneAndIdNot(phone, id);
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
        patient.setPhone(PhoneNumbers.normalizeRequired(request.phone()));
        patient.setIdCard(StringUtils.hasText(request.idCard()) ? request.idCard() : null);
        if (StringUtils.hasText(request.password())) {
            patient.setPasswordHash(PasswordHasher.hash(request.password()));
        } else if (!StringUtils.hasText(patient.getPasswordHash())) {
            patient.setPasswordHash(PasswordHasher.hash("123456"));
        }
        patient.setBirthday(request.birthday());
        patient.setAddress(request.address());
    }
}
