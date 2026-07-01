package com.hospital.registration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 系统启动入口。
 * Spring Boot 会从这里开始扫描 controller、service、repository 等组件，
 * 并加载 application.yml 中的数据库、端口和跨域配置。
 */
@SpringBootApplication
public class RegistrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(RegistrationApplication.class, args);
    }
}
