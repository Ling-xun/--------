package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.PublicAppointmentRequest;
import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.Department;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.DoctorSchedule;
import com.hospital.registration.entity.DoctorStatus;
import com.hospital.registration.repository.DepartmentRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.DoctorScheduleRepository;
import com.hospital.registration.service.AppointmentService;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final AppointmentService appointmentService;

    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() {
        return ApiResponse.ok(departmentRepository.findByEnabledTrueOrderByNameAsc());
    }

    @GetMapping("/doctors")
    public ApiResponse<List<Doctor>> doctors(@RequestParam(required = false) Long departmentId) {
        if (departmentId != null) {
            return ApiResponse.ok(doctorRepository.findByDepartmentIdAndStatusOrderByNameAsc(departmentId, DoctorStatus.ACTIVE));
        }
        return ApiResponse.ok(doctorRepository.findByStatusOrderByNameAsc(DoctorStatus.ACTIVE));
    }

    @GetMapping("/schedules")
    public ApiResponse<List<DoctorSchedule>> schedules(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDate start = from == null || from.isBefore(LocalDate.now()) ? LocalDate.now() : from;
        Specification<DoctorSchedule> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isTrue(root.get("enabled")));
            predicates.add(criteriaBuilder.equal(root.get("doctor").get("status"), DoctorStatus.ACTIVE));
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("workDate"), start));
            predicates.add(criteriaBuilder.greaterThan(root.get("totalSlots"), root.get("bookedSlots")));
            if (to != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("workDate"), to));
            }
            if (departmentId != null) {
                predicates.add(criteriaBuilder.equal(root.get("doctor").get("department").get("id"), departmentId));
            }
            if (doctorId != null) {
                predicates.add(criteriaBuilder.equal(root.get("doctor").get("id"), doctorId));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        Sort sort = Sort.by("workDate").ascending().and(Sort.by("period").ascending()).and(Sort.by("id").ascending());
        return ApiResponse.ok(scheduleRepository.findAll(spec, sort));
    }

    @PostMapping("/appointments")
    public ApiResponse<Appointment> createAppointment(@Valid @RequestBody PublicAppointmentRequest request) {
        return ApiResponse.ok("created", appointmentService.createPublic(request));
    }

    @GetMapping("/appointments/{appointmentNo}")
    public ApiResponse<Appointment> appointment(
            @PathVariable String appointmentNo,
            @RequestParam String phone
    ) {
        return ApiResponse.ok(appointmentService.findPublic(appointmentNo, phone));
    }
}
