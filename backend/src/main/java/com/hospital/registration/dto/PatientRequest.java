package com.hospital.registration.dto;

import com.hospital.registration.entity.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 患者新增/编辑请求体。
 * 手机号必填且唯一，密码为空时由服务层设置默认密码。
 */
public record PatientRequest(
        @NotBlank @Size(max = 60) String name,
        @NotNull Gender gender,
        @NotBlank @Size(max = 30) String phone,
        @Size(max = 30) String idCard,
        @Size(max = 80) String password,
        LocalDate birthday,
        @Size(max = 200) String address
) {
}
