package com.hospital.registration.service;

import com.hospital.registration.dto.DoctorRequest;
import com.hospital.registration.entity.Department;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.DepartmentRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.security.PasswordHasher;
import com.hospital.registration.util.PhoneNumbers;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 医生资料业务服务。
 * 负责医生查询、分页、增删改，以及医生门户初始密码的生成。
 */
@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public List<Doctor> findAll(Long departmentId, String keyword) {
        if (departmentId != null) {
            return doctorRepository.findByDepartmentIdOrderByNameAsc(departmentId);
        }
        if (StringUtils.hasText(keyword)) {
            return doctorRepository.findByNameContainingIgnoreCaseOrderByNameAsc(PhoneNumbers.normalizeSearchText(keyword));
        }
        return doctorRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Page<Doctor> findPage(Long departmentId, String keyword, Pageable pageable) {
        // 分页列表同时支持科室筛选和姓名/手机号模糊搜索，适合后台表格使用。
        Specification<Doctor> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (departmentId != null) {
                predicates.add(criteriaBuilder.equal(root.get("department").get("id"), departmentId));
            }
            if (StringUtils.hasText(keyword)) {
                String value = "%" + PhoneNumbers.normalizeSearchText(keyword) + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(root.get("name"), value),
                        criteriaBuilder.like(root.get("phone"), value)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        return doctorRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Doctor get(Long id) {
        return getById(id);
    }

    @Transactional
    public Doctor create(DoctorRequest request) {
        Doctor doctor = new Doctor();
        fill(doctor, request);
        return doctorRepository.save(doctor);
    }

    @Transactional
    public Doctor update(Long id, DoctorRequest request) {
        Doctor doctor = getById(id);
        fill(doctor, request);
        return doctorRepository.save(doctor);
    }

    @Transactional
    public void delete(Long id) {
        doctorRepository.delete(getById(id));
    }

    private Doctor getById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
    }

    private void fill(Doctor doctor, DoctorRequest request) {
        // 医生必须属于一个科室，保存前先校验科室是否存在。
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        doctor.setName(request.name());
        doctor.setTitle(request.title());
        doctor.setSpecialty(request.specialty());
        doctor.setPhone(PhoneNumbers.normalizeOptional(request.phone()));
        if (StringUtils.hasText(request.password())) {
            doctor.setPasswordHash(PasswordHasher.hash(request.password()));
        } else if (!StringUtils.hasText(doctor.getPasswordHash())) {
            // 新建医生且未输入密码时，使用默认密码，方便演示医生端登录。
            doctor.setPasswordHash(PasswordHasher.hash("123456"));
        }
        doctor.setConsultationFee(request.consultationFee());
        doctor.setStatus(request.status());
        doctor.setDepartment(department);
    }
}
