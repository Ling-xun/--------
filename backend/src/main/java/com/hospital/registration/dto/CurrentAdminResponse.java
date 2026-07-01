package com.hospital.registration.dto;

/**
 * 当前管理员信息响应。
 * 前端刷新页面后调用 /auth/me 恢复登录用户和角色。
 */
public record CurrentAdminResponse(
        String username,
        String displayName,
        String role
) {
}
