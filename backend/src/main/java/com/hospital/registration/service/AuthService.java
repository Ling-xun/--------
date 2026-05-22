package com.hospital.registration.service;

import com.hospital.registration.dto.AdminLoginRequest;
import com.hospital.registration.dto.AdminLoginResponse;
import com.hospital.registration.entity.AdminUser;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.repository.AdminUserRepository;
import com.hospital.registration.security.AdminSession;
import com.hospital.registration.security.PasswordHasher;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int SESSION_HOURS = 8;

    private final AdminUserRepository adminUserRepository;
    private final Map<String, AdminSession> sessions = new ConcurrentHashMap<>();

    @Transactional
    public AdminLoginResponse login(AdminLoginRequest request) {
        AdminUser admin = adminUserRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new BusinessException("管理员账号或密码错误"));
        if (!Boolean.TRUE.equals(admin.getEnabled())) {
            throw new BusinessException("管理员账号已停用");
        }
        if (!PasswordHasher.matches(request.password(), admin.getPasswordHash())) {
            throw new BusinessException("管理员账号或密码错误");
        }
        admin.setLastLoginAt(LocalDateTime.now());
        adminUserRepository.save(admin);

        String token = UUID.randomUUID().toString().replace("-", "");
        AdminSession session = new AdminSession(
                admin.getId(),
                admin.getUsername(),
                admin.getDisplayName(),
                LocalDateTime.now().plusHours(SESSION_HOURS)
        );
        sessions.put(token, session);
        return new AdminLoginResponse(token, session.username(), session.displayName());
    }

    public AdminSession validate(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        AdminSession session = sessions.get(token);
        if (session == null) {
            return null;
        }
        if (session.expiresAt().isBefore(LocalDateTime.now())) {
            sessions.remove(token);
            return null;
        }
        return session;
    }

    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            sessions.remove(token);
        }
    }
}
