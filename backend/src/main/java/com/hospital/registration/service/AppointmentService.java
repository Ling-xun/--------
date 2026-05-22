package com.hospital.registration.service;

import com.hospital.registration.dto.AppointmentCreateRequest;
import com.hospital.registration.dto.PublicAppointmentRequest;
import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.AppointmentStatus;
import com.hospital.registration.entity.DoctorSchedule;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.AppointmentRepository;
import com.hospital.registration.repository.DoctorScheduleRepository;
import com.hospital.registration.repository.PatientRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final AppointmentRepository appointmentRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public List<Appointment> findAll(AppointmentStatus status, LocalDate visitDate, Long patientId) {
        Specification<Appointment> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (visitDate != null) {
                predicates.add(criteriaBuilder.equal(root.get("visitDate"), visitDate));
            }
            if (patientId != null) {
                predicates.add(criteriaBuilder.equal(root.get("patient").get("id"), patientId));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        return appointmentRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public Appointment get(Long id) {
        return getById(id);
    }

    @Transactional
    public Appointment create(AppointmentCreateRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return createForPatient(patient, request.scheduleId(), request.note());
    }

    @Transactional
    public Appointment createPublic(PublicAppointmentRequest request) {
        Patient patient = patientRepository.findByPhone(request.phone().trim())
                .orElseGet(Patient::new);
        if (patient.getId() != null && StringUtils.hasText(request.idCard())) {
            String currentIdCard = patient.getIdCard();
            if (StringUtils.hasText(currentIdCard) && !currentIdCard.equals(request.idCard())) {
                throw new BusinessException("This phone is already bound to another id card");
            }
            if (patientRepository.existsByIdCardAndIdNot(request.idCard(), patient.getId())) {
                throw new BusinessException("Patient id card already exists");
            }
        }
        if (patient.getId() == null && StringUtils.hasText(request.idCard()) && patientRepository.existsByIdCard(request.idCard())) {
            throw new BusinessException("Patient id card already exists");
        }
        patient.setName(request.patientName());
        patient.setGender(request.gender());
        patient.setPhone(request.phone().trim());
        patient.setIdCard(StringUtils.hasText(request.idCard()) ? request.idCard().trim() : patient.getIdCard());
        patient.setBirthday(request.birthday());
        patient.setAddress(request.address());
        Patient savedPatient = patientRepository.save(patient);
        return createForPatient(savedPatient, request.scheduleId(), request.note());
    }

    @Transactional(readOnly = true)
    public Appointment findPublic(String appointmentNo, String phone) {
        return appointmentRepository.findByAppointmentNoAndPatientPhone(appointmentNo, phone)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    private Appointment createForPatient(Patient patient, Long scheduleId, String note) {
        DoctorSchedule schedule = scheduleRepository.findByIdForUpdate(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));
        if (!Boolean.TRUE.equals(schedule.getEnabled())) {
            throw new BusinessException("Schedule is disabled");
        }
        if (schedule.getWorkDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Cannot book a past schedule");
        }
        if (schedule.getBookedSlots() >= schedule.getTotalSlots()) {
            throw new BusinessException("Schedule has no remaining slots");
        }
        if (appointmentRepository.existsByPatientIdAndScheduleIdAndStatus(
                patient.getId(), schedule.getId(), AppointmentStatus.BOOKED)) {
            throw new BusinessException("Patient already booked this schedule");
        }

        schedule.setBookedSlots(schedule.getBookedSlots() + 1);
        Appointment appointment = new Appointment();
        appointment.setAppointmentNo(generateAppointmentNo());
        appointment.setPatient(patient);
        appointment.setDoctor(schedule.getDoctor());
        appointment.setSchedule(schedule);
        appointment.setVisitDate(schedule.getWorkDate());
        appointment.setPeriod(schedule.getPeriod());
        appointment.setFee(schedule.getDoctor().getConsultationFee());
        appointment.setNote(note);
        appointment.setStatus(AppointmentStatus.BOOKED);
        scheduleRepository.save(schedule);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment cancel(Long id) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new BusinessException("Only booked appointments can be cancelled");
        }
        DoctorSchedule schedule = scheduleRepository.findByIdForUpdate(appointment.getSchedule().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));
        schedule.setBookedSlots(Math.max(0, schedule.getBookedSlots() - 1));
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        scheduleRepository.save(schedule);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment complete(Long id) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new BusinessException("Only booked appointments can be completed");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
        return appointmentRepository.save(appointment);
    }

    private Appointment getById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    private String generateAppointmentNo() {
        int random = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "REG" + LocalDateTime.now().format(NO_FORMATTER) + random;
    }
}
