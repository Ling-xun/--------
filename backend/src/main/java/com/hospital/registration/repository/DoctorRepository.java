package com.hospital.registration.repository;

import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.DoctorStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    long countByStatus(DoctorStatus status);

    List<Doctor> findByStatusOrderByNameAsc(DoctorStatus status);

    List<Doctor> findByDepartmentIdOrderByNameAsc(Long departmentId);

    List<Doctor> findByDepartmentIdAndStatusOrderByNameAsc(Long departmentId, DoctorStatus status);

    List<Doctor> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<Doctor> findAllByOrderByNameAsc();
}
