package com.hospital.registration.controller;

import com.hospital.registration.dto.ApiResponse;
import com.hospital.registration.dto.DashboardStats;
import com.hospital.registration.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理看板接口。
 * 给后台首页提供科室、医生、患者、排班和预约数量统计。
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ApiResponse<DashboardStats> stats() {
        // 首页只需要一组聚合指标，具体统计逻辑放在 service 中复用和测试。
        return ApiResponse.ok(dashboardService.stats());
    }
}
