package com.hospital.registration.security;

import java.time.LocalDateTime;

/**
 * 患者端/医生端登录会话。
 * role 用来区分患者和医生，phone 用于医生门户二次校验。
 */
public record PortalSession(
        Long userId,
        String role,
        String displayName,
        String phone,
        LocalDateTime expiresAt
) {
}
