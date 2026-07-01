package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.DoctorRequest;
import com.hospital.registration.dto.PageResponse;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.security.AdminAuthInterceptor;
import com.hospital.registration.security.AdminSession;
import com.hospital.registration.service.DoctorService;
import com.hospital.registration.service.OperationLogService;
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
 * 医生管理接口。
 * 支持按科室或关键字查询医生，并在增删改时记录后台操作日志。
 */
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<Doctor>> list(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(doctorService.findAll(departmentId, keyword));
    }

    @GetMapping("/page")
    public ApiResponse<PageResponse<Doctor>> page(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        // 后台医生列表按姓名升序展示，分页参数由前端表格传入。
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        return ApiResponse.ok(PageResponse.from(doctorService.findPage(departmentId, keyword, pageRequest)));
    }

    @GetMapping("/{id}")
    public ApiResponse<Doctor> get(@PathVariable Long id) {
        return ApiResponse.ok(doctorService.get(id));
    }

    @PostMapping
    public ApiResponse<Doctor> create(@Valid @RequestBody DoctorRequest request, HttpServletRequest servletRequest) {
        Doctor doctor = doctorService.create(request);
        log(servletRequest, "新增医生", doctor);
        return ApiResponse.ok("created", doctor);
    }

    @PutMapping("/{id}")
    public ApiResponse<Doctor> update(@PathVariable Long id, @Valid @RequestBody DoctorRequest request,
            HttpServletRequest servletRequest) {
        Doctor doctor = doctorService.update(id, request);
        log(servletRequest, "编辑医生", doctor);
        return ApiResponse.ok(doctor);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        doctorService.delete(id);
        AdminSession session = current(servletRequest);
        operationLogService.record(session.role(), session.displayName(), "删除医生", "医生", id, "");
        return ApiResponse.ok(null);
    }

    private void log(HttpServletRequest request, String action, Doctor doctor) {
        // 增删改医生资料属于后台敏感操作，记录操作者和目标医生名称。
        AdminSession session = current(request);
        operationLogService.record(session.role(), session.displayName(), action, "医生", doctor.getId(), doctor.getName());
    }

    private AdminSession current(HttpServletRequest request) {
        return (AdminSession) request.getAttribute(AdminAuthInterceptor.CURRENT_ADMIN);
    }
}
