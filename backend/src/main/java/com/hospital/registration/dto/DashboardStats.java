package com.hospital.registration.dto;

/**
 * 管理看板统计数据。
 * 每个字段对应首页卡片上的一个核心指标。
 */
public record DashboardStats(
        long departmentCount,
        long activeDoctorCount,
        long patientCount,
        long todayScheduleCount,
        long bookedAppointmentCount,
        long todayAppointmentCount
) {
}
