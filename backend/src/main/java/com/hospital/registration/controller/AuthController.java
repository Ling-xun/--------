package com.hospital.registration.controller;

import com.hospital.registration.dto.AdminLoginRequest;
import com.hospital.registration.dto.AdminLoginResponse;
import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.CurrentAdminResponse;
import com.hospital.registration.security.AdminAuthInterceptor;
import com.hospital.registration.security.AdminSession;
import com.hospital.registration.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        return ApiResponse.ok("login success", authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<CurrentAdminResponse> me(HttpServletRequest request) {
        AdminSession session = (AdminSession) request.getAttribute(AdminAuthInterceptor.CURRENT_ADMIN);
        return ApiResponse.ok(new CurrentAdminResponse(session.username(), session.displayName()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            authService.logout(authorization.substring(7));
        }
        return ApiResponse.ok(null);
    }
}
