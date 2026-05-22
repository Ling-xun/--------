package com.hospital.registration.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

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
        if (new ClassPathResource("static/index.html").exists()) {
            return "forward:/index.html";
        }
        String host = request.getServerName();
        return ResponseEntity.status(302)
                .location(URI.create("http://" + host + ":5173" + request.getRequestURI()))
                .build();
    }
}
