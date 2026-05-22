package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.AppointmentCreateRequest;
import com.hospital.registration.dto.AppointmentStatusRequest;
import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.AppointmentStatus;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.service.AppointmentService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    public ApiResponse<List<Appointment>> list(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate,
            @RequestParam(required = false) Long patientId
    ) {
        return ApiResponse.ok(appointmentService.findAll(status, visitDate, patientId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Appointment> get(@PathVariable Long id) {
        return ApiResponse.ok(appointmentService.get(id));
    }

    @PostMapping
    public ApiResponse<Appointment> create(@Valid @RequestBody AppointmentCreateRequest request) {
        return ApiResponse.ok("created", appointmentService.create(request));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Appointment> cancel(@PathVariable Long id) {
        return ApiResponse.ok(appointmentService.cancel(id));
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<Appointment> complete(@PathVariable Long id) {
        return ApiResponse.ok(appointmentService.complete(id));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Appointment> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentStatusRequest request
    ) {
        return switch (request.status()) {
            case CANCELLED -> ApiResponse.ok(appointmentService.cancel(id));
            case COMPLETED -> ApiResponse.ok(appointmentService.complete(id));
            case BOOKED -> throw new BusinessException("Booked status cannot be restored");
        };
    }
}
