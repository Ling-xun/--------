package com.hospital.registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 科室新增/编辑请求体。
 * enabled 为空时服务层会默认按启用处理。
 */
public record DepartmentRequest(
        @NotBlank @Size(max = 80) String name,
        @Size(max = 80) String location,
        @Size(max = 500) String description,
        Boolean enabled
) {
}
