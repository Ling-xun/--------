package com.hospital.registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 管理员登录请求体。
 * Bean Validation 注解用于限制账号和密码不能为空、长度不能超出数据库字段。
 */
public record AdminLoginRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(max = 80) String password
) {
}
