package com.hospital.registration.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 后台管理接口拦截器。
 * 在 controller 执行前统一校验管理员 token，避免每个接口重复写登录判断。
 */
@Component
@RequiredArgsConstructor
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_ADMIN = "currentAdmin";

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = resolveToken(request);
        AdminSession session = authService.validate(token);
        if (session == null) {
            // 未登录或 token 过期时直接返回统一 JSON，前端据此跳转登录页。
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail("请先登录管理员账号")));
            return false;
        }
        request.setAttribute(CURRENT_ADMIN, session);
        return true;
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return request.getHeader("X-Admin-Token");
    }
}
