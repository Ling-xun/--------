package com.hospital.registration.repository;

import com.hospital.registration.entity.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 科室数据访问接口。
 * 提供名称唯一性校验、启用科室查询和后台列表排序查询。
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    long countByEnabledTrue();

    List<Department> findByEnabledTrueOrderByNameAsc();

    List<Department> findAllByOrderByNameAsc();
}
