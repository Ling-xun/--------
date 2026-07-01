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

/**
 * 医生排班数据访问接口。
 * 除常规查询外，提供悲观锁查询以保护并发预约时的号源扣减。
 */
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long>, JpaSpecificationExecutor<DoctorSchedule> {

    boolean existsByDoctorIdAndWorkDateAndPeriod(Long doctorId, LocalDate workDate, Period period);

    boolean existsByDoctorIdAndWorkDateAndPeriodAndIdNot(Long doctorId, LocalDate workDate, Period period, Long id);

    long countByWorkDate(LocalDate workDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DoctorSchedule s where s.id = :id")
    // 预约和取消时锁定排班行，保证 bookedSlots 更新不会互相覆盖。
    Optional<DoctorSchedule> findByIdForUpdate(@Param("id") Long id);
}
