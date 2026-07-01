package com.hospital.registration.dto;

/**
 * 管理员登录成功后的响应数据。
 * token 用于后续请求认证，username/displayName/role 用于前端展示和权限判断。
 */
public record AdminLoginResponse(
        String token,
        String username,
        String displayName,
        String role
) {
}
