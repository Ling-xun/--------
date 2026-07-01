package com.hospital.registration.config;

import com.hospital.registration.entity.AdminUser;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.entity.StaffRole;
import com.hospital.registration.repository.AdminUserRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.PatientRepository;
import com.hospital.registration.security.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 启动时补齐基础账号。
 * 这样答辩演示或首次部署时，即使数据库为空，也能直接用默认账号登录系统。
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final AdminUserRepository adminUserRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Override
    public void run(ApplicationArguments args) {
        ensureStaffUser("admin", "系统管理员", "admin123", StaffRole.ADMIN);
        ensureStaffUser("registrar", "挂号员", "registrar123", StaffRole.REGISTRAR);
        ensurePatientDoctorPasswords();
    }

    private void ensureStaffUser(String username, String displayName, String password, StaffRole role) {
        // 若账号已存在，只补齐角色；若不存在，则创建默认管理员/挂号员账号。
        adminUserRepository.findByUsername(username).ifPresentOrElse(user -> {
            if (user.getRole() == null) {
                user.setRole(role);
                adminUserRepository.save(user);
            }
        }, () -> {
            AdminUser user = new AdminUser();
            user.setUsername(username);
            user.setDisplayName(displayName);
            user.setPasswordHash(PasswordHasher.hash(password));
            user.setRole(role);
            user.setEnabled(true);
            adminUserRepository.save(user);
        });
    }

    private void ensurePatientDoctorPasswords() {
        // 兼容旧数据：没有密码哈希的患者和医生统一设置初始密码 123456。
        for (Patient patient : patientRepository.findAll()) {
            if (!StringUtils.hasText(patient.getPasswordHash())) {
                patient.setPasswordHash(PasswordHasher.hash("123456"));
                patientRepository.save(patient);
            }
        }
        for (Doctor doctor : doctorRepository.findAll()) {
            if (!StringUtils.hasText(doctor.getPasswordHash())) {
                doctor.setPasswordHash(PasswordHasher.hash("123456"));
                doctorRepository.save(doctor);
            }
        }
    }
}
