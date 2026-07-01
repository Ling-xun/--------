package com.hospital.registration.service;

import com.hospital.registration.dto.DashboardStats;
import com.hospital.registration.entity.AppointmentStatus;
import com.hospital.registration.entity.DoctorStatus;
import com.hospital.registration.repository.AppointmentRepository;
import com.hospital.registration.repository.DepartmentRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.DoctorScheduleRepository;
import com.hospital.registration.repository.PatientRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理看板统计服务。
 * 只做聚合查询，不修改数据，用于首页展示系统当前运行概况。
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        // 今日排班和今日预约按当前服务器日期统计，适合现场演示。
        LocalDate today = LocalDate.now();
        return new DashboardStats(
                departmentRepository.countByEnabledTrue(),
                doctorRepository.countByStatus(DoctorStatus.ACTIVE),
                patientRepository.count(),
                scheduleRepository.countByWorkDate(today),
                appointmentRepository.countByStatus(AppointmentStatus.BOOKED),
                appointmentRepository.countByVisitDate(today)
        );
    }
}
