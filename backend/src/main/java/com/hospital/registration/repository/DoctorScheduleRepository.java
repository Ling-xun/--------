package com.hospital.registration.repository;

import com.hospital.registration.entity.DoctorSchedule;
import com.hospital.registration.entity.Period;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long>, JpaSpecificationExecutor<DoctorSchedule> {

    boolean existsByDoctorIdAndWorkDateAndPeriod(Long doctorId, LocalDate workDate, Period period);

    boolean existsByDoctorIdAndWorkDateAndPeriodAndIdNot(Long doctorId, LocalDate workDate, Period period, Long id);

    long countByWorkDate(LocalDate workDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DoctorSchedule s where s.id = :id")
    Optional<DoctorSchedule> findByIdForUpdate(@Param("id") Long id);
}
