package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.PublicAppointmentRequest;
import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.AppointmentStatus;
import com.hospital.registration.entity.Department;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.DoctorSchedule;
import com.hospital.registration.entity.DoctorStatus;
import com.hospital.registration.repository.DepartmentRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.DoctorScheduleRepository;
import com.hospital.registration.security.PortalSession;
import com.hospital.registration.service.AppointmentService;
import com.hospital.registration.service.AuthService;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 患者端和医生端共用的公开接口。
 * 包含无需管理员登录的科室、医生、排班查询，以及患者预约和门户端操作。
 */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final AppointmentService appointmentService;
    private final AuthService authService;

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
        // 患者只能看到今天及以后、已启用、有余号且医生仍在诊的排班。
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

    @GetMapping("/appointments")
    public ApiResponse<List<Appointment>> appointments(@RequestParam String phone) {
        return ApiResponse.ok(appointmentService.findPublicByPhone(phone));
    }

    @GetMapping("/appointments/{appointmentNo}")
    public ApiResponse<Appointment> appointment(
            @PathVariable String appointmentNo,
            @RequestParam String phone
    ) {
        return ApiResponse.ok(appointmentService.findPublic(appointmentNo, phone));
    }

    @GetMapping("/doctor/appointments")
    public ApiResponse<List<Appointment>> doctorAppointments(
            HttpServletRequest servletRequest,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        PortalSession session = authService.validatePortal(resolveBearer(servletRequest), AuthService.ROLE_DOCTOR);
        if (session != null) {
            return ApiResponse.ok(appointmentService.findForDoctorPortal(
                    session.userId(), session.phone(), status, from, to
            ));
        }
        if (doctorId == null || phone == null) {
            throw new com.hospital.registration.exception.BusinessException("请先登录");
        }
        return ApiResponse.ok(appointmentService.findForDoctorPortal(doctorId, phone, status, from, to));
    }

    @PostMapping("/doctor/appointments/{id}/complete")
    public ApiResponse<Appointment> completeDoctorAppointment(
            HttpServletRequest servletRequest,
            @PathVariable Long id,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String phone
    ) {
        PortalSession session = authService.validatePortal(resolveBearer(servletRequest), AuthService.ROLE_DOCTOR);
        if (session != null) {
            return ApiResponse.ok(appointmentService.completeForDoctorPortal(id, session.userId(), session.phone()));
        }
        if (doctorId == null || phone == null) {
            throw new com.hospital.registration.exception.BusinessException("请先登录");
        }
        return ApiResponse.ok(appointmentService.completeForDoctorPortal(id, doctorId, phone));
    }

    @GetMapping("/patient/appointments")
    public ApiResponse<List<Appointment>> patientAppointments(
            HttpServletRequest servletRequest,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        PortalSession session = requirePortal(servletRequest, AuthService.ROLE_PATIENT);
        return ApiResponse.ok(appointmentService.findForPatientPortal(session.userId(), status, from, to));
    }

    @PostMapping("/patient/appointments/{id}/cancel")
    public ApiResponse<Appointment> cancelPatientAppointment(
            HttpServletRequest servletRequest,
            @PathVariable Long id
    ) {
        PortalSession session = requirePortal(servletRequest, AuthService.ROLE_PATIENT);
        return ApiResponse.ok(appointmentService.cancelForPatientPortal(id, session.userId()));
    }

    private PortalSession requirePortal(HttpServletRequest request, String role) {
        // 患者端/医生端接口使用独立门户 token，并校验访问者角色是否匹配。
        PortalSession session = authService.validatePortal(resolveBearer(request), role);
        if (session == null) {
            throw new com.hospital.registration.exception.BusinessException("请先登录");
        }
        return session;
    }

    private String resolveBearer(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return "";
    }
}
