package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.PageResponse;
import com.hospital.registration.dto.PatientRequest;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.security.AdminAuthInterceptor;
import com.hospital.registration.security.AdminSession;
import com.hospital.registration.service.OperationLogService;
import com.hospital.registration.service.PatientService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 患者管理接口。
 * 给后台挂号员和管理员维护患者档案，并记录患者资料变更日志。
 */
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<Patient>> list(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(patientService.findAll(keyword));
    }

    @GetMapping("/page")
    public ApiResponse<PageResponse<Patient>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        // 患者档案默认按创建时间倒序，最新录入的患者排在前面。
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.ok(PageResponse.from(patientService.findPage(keyword, pageRequest)));
    }

    @GetMapping("/{id}")
    public ApiResponse<Patient> get(@PathVariable Long id) {
        return ApiResponse.ok(patientService.get(id));
    }

    @PostMapping
    public ApiResponse<Patient> create(@Valid @RequestBody PatientRequest request, HttpServletRequest servletRequest) {
        Patient patient = patientService.create(request);
        log(servletRequest, "新增患者", patient);
        return ApiResponse.ok("created", patient);
    }

    @PutMapping("/{id}")
    public ApiResponse<Patient> update(@PathVariable Long id, @Valid @RequestBody PatientRequest request,
            HttpServletRequest servletRequest) {
        Patient patient = patientService.update(id, request);
        log(servletRequest, "编辑患者", patient);
        return ApiResponse.ok(patient);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        patientService.delete(id);
        AdminSession session = current(servletRequest);
        operationLogService.record(session.role(), session.displayName(), "删除患者", "患者", id, "");
        return ApiResponse.ok(null);
    }

    private void log(HttpServletRequest request, String action, Patient patient) {
        // 患者资料包含联系方式和证件信息，变更时写操作日志便于追踪。
        AdminSession session = current(request);
        operationLogService.record(session.role(), session.displayName(), action, "患者", patient.getId(), patient.getName());
    }

    private AdminSession current(HttpServletRequest request) {
        return (AdminSession) request.getAttribute(AdminAuthInterceptor.CURRENT_ADMIN);
    }
}
