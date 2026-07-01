package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.AppointmentCreateRequest;
import com.hospital.registration.dto.AppointmentStatusRequest;
import com.hospital.registration.dto.PageResponse;
import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.AppointmentStatus;
import com.hospital.registration.security.AdminAuthInterceptor;
import com.hospital.registration.security.AdminSession;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.service.AppointmentService;
import com.hospital.registration.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台挂号管理接口。
 * 主要用于挂号员现场挂号、取消预约和完成接诊，并记录操作日志。
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<Appointment>> list(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate,
            @RequestParam(required = false) Long patientId
    ) {
        return ApiResponse.ok(appointmentService.findAll(status, visitDate, patientId));
    }

    @GetMapping("/page")
    public ApiResponse<PageResponse<Appointment>> page(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate,
            @RequestParam(required = false) Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        // 后台列表采用分页查询，避免数据量变大后一次性返回过多记录。
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.ok(PageResponse.from(appointmentService.findPage(status, visitDate, patientId, pageRequest)));
    }

    @GetMapping("/{id}")
    public ApiResponse<Appointment> get(@PathVariable Long id) {
        return ApiResponse.ok(appointmentService.get(id));
    }

    @PostMapping
    public ApiResponse<Appointment> create(@Valid @RequestBody AppointmentCreateRequest request,
            HttpServletRequest servletRequest) {
        Appointment appointment = appointmentService.create(request);
        log(servletRequest, "现场挂号", appointment);
        return ApiResponse.ok("created", appointment);
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Appointment> cancel(@PathVariable Long id, HttpServletRequest servletRequest) {
        Appointment appointment = appointmentService.cancel(id);
        log(servletRequest, "取消预约", appointment);
        return ApiResponse.ok(appointment);
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<Appointment> complete(@PathVariable Long id, HttpServletRequest servletRequest) {
        Appointment appointment = appointmentService.complete(id);
        log(servletRequest, "完成接诊", appointment);
        return ApiResponse.ok(appointment);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Appointment> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentStatusRequest request,
            HttpServletRequest servletRequest
    ) {
        return switch (request.status()) {
            case CANCELLED -> cancel(id, servletRequest);
            case COMPLETED -> complete(id, servletRequest);
            case BOOKED -> throw new BusinessException("Booked status cannot be restored");
        };
    }

    private void log(HttpServletRequest request, String action, Appointment appointment) {
        // 重要业务动作写入操作日志，便于答辩时说明系统具备审计追踪能力。
        AdminSession session = (AdminSession) request.getAttribute(AdminAuthInterceptor.CURRENT_ADMIN);
        operationLogService.record(
                session.role(),
                session.displayName(),
                action,
                "预约",
                appointment.getId(),
                appointment.getAppointmentNo()
        );
    }
}
