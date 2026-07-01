package com.hospital.registration.controller;

import com.hospital.registration.dto.AdminLoginRequest;
import com.hospital.registration.dto.AdminLoginResponse;
import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.CurrentAdminResponse;
import com.hospital.registration.dto.PortalLoginRequest;
import com.hospital.registration.dto.PortalLoginResponse;
import com.hospital.registration.security.AdminAuthInterceptor;
import com.hospital.registration.security.AdminSession;
import com.hospital.registration.security.PortalSession;
import com.hospital.registration.service.AuthService;
import com.hospital.registration.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录认证控制器。
 * 管理员、患者、医生三类入口共用 AuthService 生成和校验 token。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OperationLogService operationLogService;

    @PostMapping("/login")
    public ApiResponse<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        AdminLoginResponse response = authService.login(request);
        operationLogService.record(response.role(), response.displayName(), "登录", "后台账号", null, response.username());
        return ApiResponse.ok("login success", response);
    }

    @PostMapping("/patient/login")
    public ApiResponse<PortalLoginResponse> patientLogin(@Valid @RequestBody PortalLoginRequest request) {
        PortalLoginResponse response = authService.loginPatient(request);
        operationLogService.record(response.role(), response.displayName(), "登录", "患者账号", response.id(), response.phone());
        return ApiResponse.ok("login success", response);
    }

    @PostMapping("/doctor/login")
    public ApiResponse<PortalLoginResponse> doctorLogin(@Valid @RequestBody PortalLoginRequest request) {
        PortalLoginResponse response = authService.loginDoctor(request);
        operationLogService.record(response.role(), response.displayName(), "登录", "医生账号", response.id(), response.phone());
        return ApiResponse.ok("login success", response);
    }

    @GetMapping("/me")
    public ApiResponse<CurrentAdminResponse> me(HttpServletRequest request) {
        // AdminAuthInterceptor 已经把当前管理员会话放进 request，控制器只负责返回前端需要的字段。
        AdminSession session = (AdminSession) request.getAttribute(AdminAuthInterceptor.CURRENT_ADMIN);
        return ApiResponse.ok(new CurrentAdminResponse(session.username(), session.displayName(), session.role()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            authService.logout(authorization.substring(7));
        }
        return ApiResponse.ok(null);
    }

    @GetMapping("/portal/me")
    public ApiResponse<PortalLoginResponse> portalMe(HttpServletRequest request) {
        PortalSession session = authService.validatePortal(resolveBearer(request), null);
        if (session == null) {
            return ApiResponse.fail("请先登录");
        }
        return ApiResponse.ok(new PortalLoginResponse(
                null,
                session.role(),
                session.userId(),
                session.displayName(),
                session.phone()
        ));
    }

    @PostMapping("/portal/logout")
    public ApiResponse<Void> portalLogout(HttpServletRequest request) {
        authService.logoutPortal(resolveBearer(request));
        return ApiResponse.ok(null);
    }

    private String resolveBearer(HttpServletRequest request) {
        // 前端使用 Authorization: Bearer <token> 的标准格式传递登录态。
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return "";
    }
}
