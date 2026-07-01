package com.hospital.registration.dto;

import com.hospital.registration.entity.DoctorStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record DoctorRequest(
        @NotBlank @Size(max = 60) String name,
        @NotBlank @Size(max = 60) String title,
        @Size(max = 100) String specialty,
        @Size(max = 30) String phone,
        @Size(max = 80) String password,
        @NotNull @DecimalMin("0.00") BigDecimal consultationFee,
        @NotNull DoctorStatus status,
        @NotNull Long departmentId
) {
}
