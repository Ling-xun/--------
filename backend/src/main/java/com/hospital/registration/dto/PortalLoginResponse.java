package com.hospital.registration.dto;

/**
 * 患者端/医生端登录响应。
 * role 字段告诉前端应该进入患者中心还是医生工作台。
 */
public record PortalLoginResponse(
        String token,
        String role,
        Long id,
        String displayName,
        String phone
) {
}
