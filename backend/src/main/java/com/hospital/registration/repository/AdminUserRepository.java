package com.hospital.registration.repository;

import com.hospital.registration.entity.AdminUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 后台用户数据访问接口。
 * 通过 username 查询管理员或挂号员，用于登录认证。
 */
public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByUsername(String username);
}
