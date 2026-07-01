package com.hospital.registration.dto;

/**
 * 管理看板统计数据。
 * 每个字段对应首页卡片上的一个核心指标。
 */
public record DashboardStats(
        // 科室总数。
        long departmentCount,
        // 当前在诊医生数量。
        long activeDoctorCount,
        // 已登记患者档案数量。
        long patientCount,
        // 今天的排班条数。
        long todayScheduleCount,
        // 当前仍处于已预约状态的记录数。
        long bookedAppointmentCount,
        // 今天需要就诊的预约数量。
        long todayAppointmentCount
) {
}
