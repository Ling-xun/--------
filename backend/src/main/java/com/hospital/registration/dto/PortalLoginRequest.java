package com.hospital.registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 患者端/医生端登录请求体。
 * 两类门户登录都使用手机号和密码，因此共用该结构。
 */
public record PortalLoginRequest(
        @NotBlank @Size(max = 30) String phone,
        @NotBlank @Size(max = 80) String password
) {
}
