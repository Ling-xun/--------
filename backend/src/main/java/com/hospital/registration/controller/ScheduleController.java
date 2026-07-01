package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.ScheduleRequest;
import com.hospital.registration.entity.DoctorSchedule;
import com.hospital.registration.service.ScheduleService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
 * 排班管理接口。
 * 后台管理员通过该接口维护医生出诊日期、时段和号源数量。
 */
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping
    public ApiResponse<List<DoctorSchedule>> list(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        // 排班查询常用于日历/表格过滤，可按医生和日期范围组合筛选。
        return ApiResponse.ok(scheduleService.findAll(doctorId, from, to));
    }

    @GetMapping("/{id}")
    public ApiResponse<DoctorSchedule> get(@PathVariable Long id) {
        return ApiResponse.ok(scheduleService.get(id));
    }

    @PostMapping
    public ApiResponse<DoctorSchedule> create(@Valid @RequestBody ScheduleRequest request) {
        return ApiResponse.ok("created", scheduleService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<DoctorSchedule> update(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return ApiResponse.ok(scheduleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        scheduleService.delete(id);
        return ApiResponse.ok(null);
    }
}
