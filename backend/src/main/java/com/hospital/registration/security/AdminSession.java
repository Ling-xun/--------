package com.hospital.registration.security;

import java.time.LocalDateTime;

/**
 * 管理员登录会话。
 * 该对象保存在 AuthService 的内存 Map 中，并在拦截器中放入 request。
 */
public record AdminSession(
        Long adminId,
        String username,
        String displayName,
        String role,
        LocalDateTime expiresAt
) {
}
