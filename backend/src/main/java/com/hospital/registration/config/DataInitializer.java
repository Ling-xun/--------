package com.hospital.registration.config;

import com.hospital.registration.entity.AdminUser;
import com.hospital.registration.repository.AdminUserRepository;
import com.hospital.registration.security.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final AdminUserRepository adminUserRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (adminUserRepository.count() > 0) {
            return;
        }
        AdminUser admin = new AdminUser();
        admin.setUsername("admin");
        admin.setDisplayName("系统管理员");
        admin.setPasswordHash(PasswordHasher.hash("admin123"));
        admin.setEnabled(true);
        adminUserRepository.save(admin);
    }
}
