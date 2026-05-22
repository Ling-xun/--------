package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.DoctorRequest;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.service.DoctorService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ApiResponse<List<Doctor>> list(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(doctorService.findAll(departmentId, keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<Doctor> get(@PathVariable Long id) {
        return ApiResponse.ok(doctorService.get(id));
    }

    @PostMapping
    public ApiResponse<Doctor> create(@Valid @RequestBody DoctorRequest request) {
        return ApiResponse.ok("created", doctorService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Doctor> update(@PathVariable Long id, @Valid @RequestBody DoctorRequest request) {
        return ApiResponse.ok(doctorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ApiResponse.ok(null);
    }
}
