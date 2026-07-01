package com.hospital.registration.service;

import com.hospital.registration.dto.PatientRequest;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.PatientRepository;
import com.hospital.registration.security.PasswordHasher;
import com.hospital.registration.util.IdCards;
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

/**
 * 患者资料业务服务。
 * 负责患者档案查询、分页、增删改，并保证手机号和身份证号不重复。
 */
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
        // 患者表格分页查询按姓名或手机号模糊匹配，手机号会先去掉展示用空格。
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
        // 手机号是患者登录和预约查询的重要标识，因此必须唯一。
        String phone = PhoneNumbers.normalizeRequired(request.phone());
        boolean phoneExists = id == null
                ? patientRepository.existsByPhone(phone)
                : patientRepository.existsByPhoneAndIdNot(phone, id);
        if (phoneExists) {
            throw new BusinessException("Patient phone already exists");
        }
        String idCard = IdCards.normalizeOptional(request.idCard());
        if (StringUtils.hasText(idCard)) {
            boolean idCardExists = id == null
                    ? patientRepository.existsByIdCard(idCard)
                    : patientRepository.existsByIdCardAndIdNot(idCard, id);
            if (idCardExists) {
                throw new BusinessException("Patient id card already exists");
            }
        }
    }

    private void fill(Patient patient, PatientRequest request) {
        // 保存前统一清洗手机号格式，数据库只存 11 位数字。
        patient.setName(request.name());
        patient.setGender(request.gender());
        patient.setPhone(PhoneNumbers.normalizeRequired(request.phone()));
        patient.setIdCard(IdCards.normalizeOptional(request.idCard()));
        if (StringUtils.hasText(request.password())) {
            patient.setPasswordHash(PasswordHasher.hash(request.password()));
        } else if (!StringUtils.hasText(patient.getPasswordHash())) {
            patient.setPasswordHash(PasswordHasher.hash("123456"));
        }
        patient.setBirthday(request.birthday());
        patient.setAddress(request.address());
    }
}
