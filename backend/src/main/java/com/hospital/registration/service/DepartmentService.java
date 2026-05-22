package com.hospital.registration.service;

import com.hospital.registration.dto.DepartmentRequest;
import com.hospital.registration.entity.Department;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.DepartmentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Department get(Long id) {
        return getById(id);
    }

    @Transactional
    public Department create(DepartmentRequest request) {
        if (departmentRepository.existsByName(request.name())) {
            throw new BusinessException("Department name already exists");
        }
        Department department = new Department();
        fill(department, request);
        return departmentRepository.save(department);
    }

    @Transactional
    public Department update(Long id, DepartmentRequest request) {
        if (departmentRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new BusinessException("Department name already exists");
        }
        Department department = getById(id);
        fill(department, request);
        return departmentRepository.save(department);
    }

    @Transactional
    public void delete(Long id) {
        Department department = getById(id);
        departmentRepository.delete(department);
    }

    private Department getById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
    }

    private void fill(Department department, DepartmentRequest request) {
        department.setName(request.name());
        department.setLocation(request.location());
        department.setDescription(request.description());
        department.setEnabled(request.enabled() == null || request.enabled());
    }
}
