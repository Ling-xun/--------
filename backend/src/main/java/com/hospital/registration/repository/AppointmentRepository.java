package com.hospital.registration.repository;

import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.AppointmentStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 预约数据访问接口。
 * 继承 JpaSpecificationExecutor 后，可支持服务层按状态、日期、患者动态组合查询条件。
 */
public interface AppointmentRepository extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {

    Optional<Appointment> findByAppointmentNoAndPatientPhone(String appointmentNo, String phone);

    List<Appointment> findByPatientPhoneOrderByCreatedAtDesc(String phone);

    boolean existsByPatientIdAndScheduleIdAndStatus(Long patientId, Long scheduleId, AppointmentStatus status);

    long countByStatus(AppointmentStatus status);

    long countByVisitDate(LocalDate visitDate);
}
