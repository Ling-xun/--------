package com.hospital.registration.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 前端入口转发控制器。
 * 打包后把 Vue 路由转发到 static/index.html；开发环境则跳转到 Vite 端口。
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public Object home(HttpServletRequest request) {
        return frontend(request);
    }

    @GetMapping({
            "/user",
            "/login",
            "/admin",
            "/admin/login",
            "/dashboard",
            "/departments",
            "/doctors",
            "/patients",
            "/schedules",
            "/appointments"
    })
    public Object appRoute(HttpServletRequest request) {
        return frontend(request);
    }

    private Object frontend(HttpServletRequest request) {
        // Jar 包中存在前端构建产物时走单体部署，否则认为是本地前后端分离开发。
        if (new ClassPathResource("static/index.html").exists()) {
            return "forward:/index.html";
        }
        String host = request.getServerName();
        return ResponseEntity.status(302)
                .location(URI.create("http://" + host + ":5173" + request.getRequestURI()))
                .build();
    }
}
