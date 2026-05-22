package com.hospital.registration.repository;

import com.hospital.registration.entity.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    long countByEnabledTrue();

    List<Department> findByEnabledTrueOrderByNameAsc();

    List<Department> findAllByOrderByNameAsc();
}
