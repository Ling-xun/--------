package com.hospital.registration.repository;

import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.AppointmentStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppointmentRepository extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {

    Optional<Appointment> findByAppointmentNoAndPatientPhone(String appointmentNo, String phone);

    List<Appointment> findByPatientPhoneOrderByCreatedAtDesc(String phone);

    boolean existsByPatientIdAndScheduleIdAndStatus(Long patientId, Long scheduleId, AppointmentStatus status);

    long countByStatus(AppointmentStatus status);

    long countByVisitDate(LocalDate visitDate);
}
