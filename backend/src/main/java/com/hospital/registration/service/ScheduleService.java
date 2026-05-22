package com.hospital.registration.service;

import com.hospital.registration.dto.ScheduleRequest;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.DoctorSchedule;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.DoctorScheduleRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public List<DoctorSchedule> findAll(Long doctorId, LocalDate from, LocalDate to) {
        Specification<DoctorSchedule> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (doctorId != null) {
                predicates.add(criteriaBuilder.equal(root.get("doctor").get("id"), doctorId));
            }
            if (from != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("workDate"), from));
            }
            if (to != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("workDate"), to));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        Sort sort = Sort.by("workDate").ascending().and(Sort.by("period").ascending()).and(Sort.by("id").ascending());
        return scheduleRepository.findAll(spec, sort);
    }

    @Transactional(readOnly = true)
    public DoctorSchedule get(Long id) {
        return getById(id);
    }

    @Transactional
    public DoctorSchedule create(ScheduleRequest request) {
        validateScheduleDate(request.workDate());
        if (scheduleRepository.existsByDoctorIdAndWorkDateAndPeriod(request.doctorId(), request.workDate(), request.period())) {
            throw new BusinessException("Schedule already exists");
        }
        DoctorSchedule schedule = new DoctorSchedule();
        fill(schedule, request);
        return scheduleRepository.save(schedule);
    }

    @Transactional
    public DoctorSchedule update(Long id, ScheduleRequest request) {
        validateScheduleDate(request.workDate());
        DoctorSchedule schedule = getById(id);
        if (scheduleRepository.existsByDoctorIdAndWorkDateAndPeriodAndIdNot(
                request.doctorId(), request.workDate(), request.period(), id)) {
            throw new BusinessException("Schedule already exists");
        }
        if (request.totalSlots() < schedule.getBookedSlots()) {
            throw new BusinessException("Total slots cannot be less than booked slots");
        }
        fill(schedule, request);
        return scheduleRepository.save(schedule);
    }

    @Transactional
    public void delete(Long id) {
        DoctorSchedule schedule = getById(id);
        if (schedule.getBookedSlots() > 0) {
            throw new BusinessException("Booked schedule cannot be deleted");
        }
        scheduleRepository.delete(schedule);
    }

    private DoctorSchedule getById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));
    }

    private void fill(DoctorSchedule schedule, ScheduleRequest request) {
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        schedule.setDoctor(doctor);
        schedule.setWorkDate(request.workDate());
        schedule.setPeriod(request.period());
        schedule.setTotalSlots(request.totalSlots());
        schedule.setEnabled(request.enabled() == null || request.enabled());
    }

    private void validateScheduleDate(LocalDate workDate) {
        if (workDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Schedule date cannot be in the past");
        }
    }
}
