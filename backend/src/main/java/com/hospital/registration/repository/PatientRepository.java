package com.hospital.registration.repository;

import com.hospital.registration.entity.Patient;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 患者数据访问接口。
 * 手机号和身份证号唯一性校验都集中在这里，供患者管理和公开预约复用。
 */
public interface PatientRepository extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {

    Optional<Patient> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    boolean existsByIdCard(String idCard);

    boolean existsByIdCardAndIdNot(String idCard, Long id);

    List<Patient> findByNameContainingIgnoreCaseOrPhoneContainingOrderByCreatedAtDesc(String name, String phone);
}
