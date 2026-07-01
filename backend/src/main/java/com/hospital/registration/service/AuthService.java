package com.hospital.registration.service;

import com.hospital.registration.dto.AdminLoginRequest;
import com.hospital.registration.dto.AdminLoginResponse;
import com.hospital.registration.dto.PortalLoginRequest;
import com.hospital.registration.dto.PortalLoginResponse;
import com.hospital.registration.entity.AdminUser;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.repository.AdminUserRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.PatientRepository;
import com.hospital.registration.security.AdminSession;
import com.hospital.registration.security.PasswordHasher;
import com.hospital.registration.security.PortalSession;
import com.hospital.registration.util.PhoneNumbers;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 登录会话服务。
 * 本项目为课程设计，使用内存 Map 保存 token；生产环境可替换为 Redis 或数据库会话表。
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int SESSION_HOURS = 8;
    public static final String ROLE_PATIENT = "PATIENT";
    public static final String ROLE_DOCTOR = "DOCTOR";

    private final AdminUserRepository adminUserRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final Map<String, AdminSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, PortalSession> portalSessions = new ConcurrentHashMap<>();

    @Transactional
    public AdminLoginResponse login(AdminLoginRequest request) {
        // 登录流程：查账号 -> 校验启用状态 -> 校验密码哈希 -> 生成 8 小时有效 token。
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
                admin.getRole().name(),
                LocalDateTime.now().plusHours(SESSION_HOURS)
        );
        sessions.put(token, session);
        return new AdminLoginResponse(token, session.username(), session.displayName(), session.role());
    }

    public AdminSession validate(String token) {
        // 每次访问后台接口时都会走这里，过期 token 会被及时清理。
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

    @Transactional(readOnly = true)
    public PortalLoginResponse loginPatient(PortalLoginRequest request) {
        // 患者端使用手机号登录，密码哈希为空的旧数据会被视为不可登录。
        String phone = PhoneNumbers.normalizeRequired(request.phone());
        Patient patient = patientRepository.findByPhone(phone)
                .orElseThrow(() -> new BusinessException("患者手机号或密码错误"));
        if (!StringUtils.hasText(patient.getPasswordHash())
                || !PasswordHasher.matches(request.password(), patient.getPasswordHash())) {
            throw new BusinessException("患者手机号或密码错误");
        }
        return createPortalSession(ROLE_PATIENT, patient.getId(), patient.getName(), patient.getPhone());
    }

    @Transactional(readOnly = true)
    public PortalLoginResponse loginDoctor(PortalLoginRequest request) {
        // 医生端同样使用手机号登录，便于医生直接进入个人工作台。
        String phone = PhoneNumbers.normalizeRequired(request.phone());
        Doctor doctor = doctorRepository.findByPhone(phone)
                .orElseThrow(() -> new BusinessException("医生手机号或密码错误"));
        if (!StringUtils.hasText(doctor.getPasswordHash())
                || !PasswordHasher.matches(request.password(), doctor.getPasswordHash())) {
            throw new BusinessException("医生手机号或密码错误");
        }
        return createPortalSession(ROLE_DOCTOR, doctor.getId(), doctor.getName(), doctor.getPhone());
    }

    public PortalSession validatePortal(String token, String expectedRole) {
        // expectedRole 为空时只校验 token；有值时同时限制患者/医生角色。
        if (!StringUtils.hasText(token)) {
            return null;
        }
        PortalSession session = portalSessions.get(token);
        if (session == null) {
            return null;
        }
        if (session.expiresAt().isBefore(LocalDateTime.now())) {
            portalSessions.remove(token);
            return null;
        }
        if (StringUtils.hasText(expectedRole) && !expectedRole.equals(session.role())) {
            return null;
        }
        return session;
    }

    public void logoutPortal(String token) {
        if (StringUtils.hasText(token)) {
            portalSessions.remove(token);
        }
    }

    private PortalLoginResponse createPortalSession(String role, Long userId, String displayName, String phone) {
        // 患者和医生共用门户会话结构，通过 role 区分身份。
        String token = UUID.randomUUID().toString().replace("-", "");
        PortalSession session = new PortalSession(
                userId,
                role,
                displayName,
                phone,
                LocalDateTime.now().plusHours(SESSION_HOURS)
        );
        portalSessions.put(token, session);
        return new PortalLoginResponse(token, role, userId, displayName, phone);
    }
}
