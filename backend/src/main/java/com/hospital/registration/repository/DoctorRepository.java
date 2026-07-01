package com.hospital.registration.repository;

import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.DoctorStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DoctorRepository extends JpaRepository<Doctor, Long>, JpaSpecificationExecutor<Doctor> {

    long countByStatus(DoctorStatus status);

    List<Doctor> findByStatusOrderByNameAsc(DoctorStatus status);

    Optional<Doctor> findByPhone(String phone);

    List<Doctor> findByDepartmentIdOrderByNameAsc(Long departmentId);

    List<Doctor> findByDepartmentIdAndStatusOrderByNameAsc(Long departmentId, DoctorStatus status);

    List<Doctor> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<Doctor> findAllByOrderByNameAsc();
}
