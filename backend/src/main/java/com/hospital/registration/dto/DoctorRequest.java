package com.hospital.registration.dto;

import com.hospital.registration.entity.DoctorStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 医生新增/编辑请求体。
 * 包含基础资料、登录密码、挂号费、状态以及所属科室 id。
 */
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
